package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.BuildQueueItem
import com.example.data.local.entity.FarmTarget
import com.example.data.local.entity.LogEvent
import com.example.data.repository.TWRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class TWViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TWRepository

    // Login system states (persisted via SharedPreferences)
    private val sharedPrefs = application.getSharedPreferences("tw_login_prefs", Context.MODE_PRIVATE)

    private val _isLoggedIn = MutableStateFlow(sharedPrefs.getBoolean("is_logged_in", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loggedInUser = MutableStateFlow(sharedPrefs.getString("logged_in_user", null))
    val loggedInUser: StateFlow<String?> = _loggedInUser.asStateFlow()

    private val _loggedInWorld = MutableStateFlow(sharedPrefs.getString("logged_in_world", "Mundo 120"))
    val loggedInWorld: StateFlow<String?> = _loggedInWorld.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Auto builder configurations
    private val _autoBuildStrategy = MutableStateFlow(sharedPrefs.getString("auto_build_strategy", "balanced") ?: "balanced")
    val autoBuildStrategy: StateFlow<String> = _autoBuildStrategy.asStateFlow()

    private val _autoBuildInfinite = MutableStateFlow(sharedPrefs.getBoolean("auto_build_infinite", true))
    val autoBuildInfinite: StateFlow<Boolean> = _autoBuildInfinite.asStateFlow()

    val allTargets: StateFlow<List<FarmTarget>>
    val buildQueue: StateFlow<List<BuildQueueItem>>
    val recentLogs: StateFlow<List<LogEvent>>

    // Live Simulated State
    private val _villageName = MutableStateFlow("Aldeia Imperial (500|500)")
    val villageName = _villageName.asStateFlow()

    private val _wood = MutableStateFlow(1000.0)
    val wood = _wood.asStateFlow()

    private val _clay = MutableStateFlow(1000.0)
    val clay = _clay.asStateFlow()

    private val _iron = MutableStateFlow(1000.0)
    val iron = _iron.asStateFlow()

    private val _woodProd = MutableStateFlow(10.0) // per second at 1x
    val woodProd = _woodProd.asStateFlow()

    private val _clayProd = MutableStateFlow(10.0) // per second at 1x
    val clayProd = _clayProd.asStateFlow()

    private val _ironProd = MutableStateFlow(8.0) // per second at 1x
    val ironProd = _ironProd.asStateFlow()

    // Troops
    private val _spears = MutableStateFlow(10)
    val spears = _spears.asStateFlow()

    private val _swords = MutableStateFlow(5)
    val swords = _swords.asStateFlow()

    private val _lightCav = MutableStateFlow(0)
    val lightCav = _lightCav.asStateFlow()

    // Bot Configs
    private val _isFarmBotActive = MutableStateFlow(false)
    val isFarmBotActive = _isFarmBotActive.asStateFlow()

    private val _isBuildBotActive = MutableStateFlow(false)
    val isBuildBotActive = _isBuildBotActive.asStateFlow()

    private val _isRecruitBotActive = MutableStateFlow(false)
    val isRecruitBotActive = _isRecruitBotActive.asStateFlow()

    // Simulation multiplier: 1x, 5x, 20x, 100x
    private val _simSpeed = MutableStateFlow(1)
    val simSpeed = _simSpeed.asStateFlow()

    // Stats
    private val _totalFarmsSent = MutableStateFlow(0)
    val totalFarmsSent = _totalFarmsSent.asStateFlow()

    private val _totalLootedWood = MutableStateFlow(0)
    val totalLootedWood = _totalLootedWood.asStateFlow()

    private val _totalLootedClay = MutableStateFlow(0)
    val totalLootedClay = _totalLootedClay.asStateFlow()

    private val _totalLootedIron = MutableStateFlow(0)
    val totalLootedIron = _totalLootedIron.asStateFlow()

    private var simJob: Job? = null

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TWRepository(db.farmTargetDao(), db.buildQueueDao(), db.logEventDao())

        allTargets = repository.allTargets.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        buildQueue = repository.buildQueue.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        recentLogs = repository.recentLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed default parameters if database is empty
        viewModelScope.launch {
            delay(300)
            if (allTargets.value.isEmpty()) {
                seedInitialData()
            }
        }

        // Start main simulation loops
        startSimulation()
    }

    private suspend fun seedInitialData() {
        val targets = listOf(
            FarmTarget(name = "Aldeia Bárbara", x = 502, y = 499, distance = 4.2, template = "A"),
            FarmTarget(name = "Aldeia Bárbara", x = 497, y = 501, distance = 3.6, template = "A"),
            FarmTarget(name = "Aldeia de Bônus (Madeira)", x = 505, y = 502, distance = 6.0, template = "B")
        )
        for (target in targets) {
            repository.insertTarget(target)
        }

        val builds = listOf(
            BuildQueueItem(buildingName = "Bosque (Madeira)", buildingType = "wood", targetLevel = 10, woodCost = 250, clayCost = 200, ironCost = 150, durationSeconds = 15),
            BuildQueueItem(buildingName = "Poço de Argila", buildingType = "clay", targetLevel = 10, woodCost = 220, clayCost = 260, ironCost = 180, durationSeconds = 20),
            BuildQueueItem(buildingName = "Mina de Ferro", buildingType = "iron", targetLevel = 8, woodCost = 200, clayCost = 180, ironCost = 240, durationSeconds = 25),
            BuildQueueItem(buildingName = "Quartel", buildingType = "barracks", targetLevel = 3, woodCost = 350, clayCost = 300, ironCost = 250, durationSeconds = 35),
            BuildQueueItem(buildingName = "Muralha", buildingType = "wall", targetLevel = 2, woodCost = 400, clayCost = 500, ironCost = 300, durationSeconds = 40)
        )
        for (build in builds) {
            repository.insertQueueItem(build)
        }

        repository.insertLog(LogEvent(tag = "System", message = "TW Bot Sim iniciado. Configurações padrão carregadas."))
    }

    private fun startSimulation() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            var tickCount = 0L
            while (true) {
                val speed = _simSpeed.value
                val delayTime = 1000L / speed
                delay(delayTime)

                tickCount++

                // 1. Core Resource Production
                produceResources()

                // 2. Automated Farm Bot
                if (_isFarmBotActive.value && tickCount % 5 == 0L) {
                    runFarmBot()
                }

                // 3. Automated Building Bot
                if (_isBuildBotActive.value) {
                    runBuildBot()
                }

                // 4. Automated Recruiting Bot
                if (_isRecruitBotActive.value && tickCount % 12 == 0L) {
                    runRecruitBot()
                }
            }
        }
    }

    private fun produceResources() {
        // Base rate + additions from simulated level increases
        val woodProdRate = _woodProd.value / 60.0  // rate per Tick (60 ticks ≈ a standard set, but let's treat tick as second-like for faster simulation play!)
        val clayProdRate = _clayProd.value / 60.0
        val ironProdRate = _ironProd.value / 60.0

        _wood.value += woodProdRate
        _clay.value += clayProdRate
        _iron.value += ironProdRate
    }

    private fun runFarmBot() {
        viewModelScope.launch {
            val targets = allTargets.value.filter { it.isEnabled }
            if (targets.isEmpty()) return@launch

            // Choose the target with the oldest last attack time
            val target = targets.minByOrNull { it.lastAttackTime } ?: return@launch

            // Determine templates
            // Template A: 2 Light Cavalry or 5 Spears
            // Template B: 5 Spears, 5 Swords
            val isA = target.template == "A"
            val hasTroops = if (isA) {
                _lightCav.value >= 2 || _spears.value >= 5
            } else {
                _spears.value >= 5 && _swords.value >= 5
            }

            if (!hasTroops) {
                repository.insertLog(
                    LogEvent(
                        tag = "FarmBot",
                        message = "Farm cancelado para (${target.x}|${target.y}): Tropas insuficientes para o template ${target.template}."
                    )
                )
                return@launch
            }

            // Deduct troops "on the way" (actually we just keep it simple/smooth for a mobile simulation game)
            // Let's deduct some resources representing the trip, but wait, farming loot comes BACK!
            val lootWood = Random.nextInt(80, 200)
            val lootClay = Random.nextInt(80, 180)
            val lootIron = Random.nextInt(60, 150)

            _wood.value += lootWood
            _clay.value += lootClay
            _iron.value += lootIron

            _totalFarmsSent.value += 1
            _totalLootedWood.value += lootWood
            _totalLootedClay.value += lootClay
            _totalLootedIron.value += lootIron

            val updatedTarget = target.copy(
                lastAttackTime = System.currentTimeMillis(),
                lootsCount = target.lootsCount + 1,
                lastLootWood = lootWood,
                lastLootClay = lootClay,
                lastLootIron = lootIron
            )
            repository.updateTarget(updatedTarget)

            repository.insertLog(
                LogEvent(
                    tag = "FarmBot",
                    message = "Ataque enviado com sucesso para (${target.x}|${target.y}) [Template ${target.template}]",
                    detail = "Loot obtido: 🪵 $lootWood | 🧱 $lootClay | 🪨 $lootIron"
                )
            )
        }
    }

    private fun runBuildBot() {
        viewModelScope.launch {
            val currentQueue = buildQueue.value
            val activeItem = currentQueue.firstOrNull { it.status == 1 }

            if (activeItem != null) {
                // Tick progress
                val speedCoeff = 0.05f * _simSpeed.value.toFloat() // increments progress fast if speed is high
                val newProgress = activeItem.progress + speedCoeff
                if (newProgress >= 1f) {
                    // Completed!
                    val completedItem = activeItem.copy(status = 2, progress = 1f)
                    repository.updateQueueItem(completedItem)

                    // Apply building logic (increase resource production rates)
                    when (completedItem.buildingType) {
                        "wood" -> _woodProd.value += 5.5
                        "clay" -> _clayProd.value += 5.0
                        "iron" -> _ironProd.value += 4.5
                        "barracks" -> {
                            // unlock recruitment
                        }
                    }

                    repository.insertLog(
                        LogEvent(
                            tag = "BuildBot",
                            message = "Construção concluída: ${completedItem.buildingName} nível ${completedItem.targetLevel}!",
                            detail = "Aumentou a receita de recursos correspondentes!"
                        )
                    )
                } else {
                    repository.updateQueueItem(activeItem.copy(progress = newProgress))
                }
            } else {
                // Try to start the next Pending building if we have resources
                val nextPending = currentQueue.firstOrNull { it.status == 0 }

                if (nextPending != null) {
                    if (_wood.value >= nextPending.woodCost &&
                        _clay.value >= nextPending.clayCost &&
                        _iron.value >= nextPending.ironCost
                    ) {
                        // Deduct resources
                        _wood.value -= nextPending.woodCost
                        _clay.value -= nextPending.clayCost
                        _iron.value -= nextPending.ironCost

                        val startedItem = nextPending.copy(status = 1, progress = 0.01f)
                        repository.updateQueueItem(startedItem)

                        repository.insertLog(
                            LogEvent(
                                tag = "BuildBot",
                                message = "Iniciado auto-upgrade: ${nextPending.buildingName} para Nível ${nextPending.targetLevel}",
                                detail = "Recursos descontados: 🪵 ${nextPending.woodCost} | 🧱 ${nextPending.clayCost} | 🪨 ${nextPending.ironCost}"
                            )
                        )
                    }
                } else if (_autoBuildInfinite.value) {
                    triggerAutoPreenchimento()
                }
            }
        }
    }

    private fun runRecruitBot() {
        viewModelScope.launch {
            // Decide what to recruit
            // Spearman cost: 50 Wood, 30 Clay, 10 Iron
            // Swordman cost: 30 Wood, 30 Clay, 70 Iron
            // Light Cav cost: 125 Wood, 100 Clay, 250 Iron
            val rand = Random.nextInt(0, 3)
            when (rand) {
                0 -> {
                    if (_wood.value >= 50 && _clay.value >= 30 && _iron.value >= 10) {
                        _wood.value -= 50
                        _clay.value -= 30
                        _iron.value -= 10
                        _spears.value += 1
                        repository.insertLog(
                            LogEvent(
                                tag = "RecruitBot",
                                message = "Recrutado: 1 Lanceiro (Porteiro de Quartel)",
                                detail = "Novas tropas prontas para saque."
                            )
                        )
                    }
                }
                1 -> {
                    if (_wood.value >= 30 && _clay.value >= 30 && _iron.value >= 70) {
                        _wood.value -= 30
                        _clay.value -= 30
                        _iron.value -= 70
                        _swords.value += 1
                        repository.insertLog(
                            LogEvent(
                                tag = "RecruitBot",
                                message = "Recrutado: 1 Espadachim (Defensor de Muralha)",
                                detail = "Muralha conta com reforço."
                            )
                        )
                    }
                }
                2 -> {
                    if (_wood.value >= 125 && _clay.value >= 100 && _iron.value >= 250) {
                        _wood.value -= 125
                        _clay.value -= 100
                        _iron.value -= 250
                        _lightCav.value += 1
                        repository.insertLog(
                            LogEvent(
                                tag = "RecruitBot",
                                message = "Recrutado: 1 Cavalaria Leve (Veloz saqueador)",
                                detail = "Farms agora serão mais eficientes!"
                            )
                        )
                    }
                }
            }
        }
    }

    // Interactive actions
    fun setSimSpeed(speed: Int) {
        _simSpeed.value = speed
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "System",
                    message = "Velocidade de simulação ajustada para ${speed}x."
                )
            )
        }
        startSimulation()
    }

    fun setVillageName(name: String) {
        if (name.isNotBlank()) {
            _villageName.value = name
        }
    }

    fun addFarmTarget(name: String, x: Int, y: Int, template: String) {
        viewModelScope.launch {
            val dist = kotlin.math.hypot((x - 500).toDouble(), (y - 500).toDouble())
            val target = FarmTarget(
                name = name.ifBlank { "Aldeia Bárbara Abissal" },
                x = x,
                y = y,
                distance = String.format("%.1f", dist).replace(',', '.').toDoubleOrNull() ?: dist,
                template = template
            )
            repository.insertTarget(target)
            repository.insertLog(
                LogEvent(
                    tag = "System",
                    message = "Novo alvo adicionado: ${target.name} (${target.x}|${target.y})"
                )
            )
        }
    }

    fun toggleTarget(id: Int, isEnabled: Boolean) {
        viewModelScope.launch {
            val target = allTargets.value.firstOrNull { it.id == id }
            if (target != null) {
                repository.updateTarget(target.copy(isEnabled = isEnabled))
            }
        }
    }

    fun deleteTarget(id: Int) {
        viewModelScope.launch {
            repository.deleteTargetById(id)
        }
    }

    fun addBuildingToQueue(type: String, level: Int) {
        viewModelScope.launch {
            val name = when (type) {
                "hq" -> "Edifício Principal"
                "wood" -> "Bosque (Madeira)"
                "clay" -> "Poço de Argila"
                "iron" -> "Mina de Ferro"
                "barracks" -> "Quartel"
                "wall" -> "Muralha"
                else -> "Armazém"
            }
            val woodC = level * 35
            val clayC = level * 32
            val ironC = level * 28
            val dur = level * 5

            val item = BuildQueueItem(
                buildingName = name,
                buildingType = type,
                targetLevel = level,
                woodCost = woodC,
                clayCost = clayC,
                ironCost = ironC,
                durationSeconds = dur
            )
            repository.insertQueueItem(item)
            repository.insertLog(
                LogEvent(
                    tag = "System",
                    message = "Fila de Construção atualizada: $name nível $level adicionado."
                )
            )
        }
    }

    fun deleteQueueItem(id: Int) {
        viewModelScope.launch {
            repository.deleteQueueItemById(id)
        }
    }

    fun toggleFarmBot(active: Boolean) {
        _isFarmBotActive.value = active
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "System",
                    message = if (active) "Farming de Saques automático ATIVADO." else "Farming de Saques automático DESATIVADO."
                )
            )
        }
    }

    fun toggleBuildBot(active: Boolean) {
        _isBuildBotActive.value = active
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "System",
                    message = if (active) "Construção de Edifícios automática ATIVADA." else "Construção de Edifícios automática DESATIVADA."
                )
            )
        }
    }

    fun toggleRecruitBot(active: Boolean) {
        _isRecruitBotActive.value = active
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "System",
                    message = if (active) "Recrutamento automático de tropas ATIVADO." else "Recrutamento automático de tropas DESATIVADO."
                )
            )
        }
    }

    fun addManualResources() {
        // Safe play test add resources button
        _wood.value += 500
        _clay.value += 500
        _iron.value += 500
        viewModelScope.launch {
            repository.insertLog(LogEvent(tag = "System", message = "Recursos manuais de emergência adicionados (+500 cada)."))
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun tryLogin(username: String, password: CharSequence, world: String): Boolean {
        _loginError.value = null
        val trimmedUser = username.trim()
        if (trimmedUser.isBlank() || password.isEmpty()) {
            _loginError.value = "Preencha todos os campos."
            return false
        }
        val userKey = "user_$trimmedUser"
        val storedPassword = sharedPrefs.getString(userKey, null)
        if (storedPassword == null) {
            _loginError.value = "Usuário não registrado. Crie uma conta."
            return false
        }
        if (storedPassword != password.toString()) {
            _loginError.value = "Senha incorreta para o jogador."
            return false
        }
        
        // Success
        sharedPrefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("logged_in_user", trimmedUser)
            .putString("logged_in_world", world)
            .apply()
            
        _loggedInUser.value = trimmedUser
        _loggedInWorld.value = world
        _isLoggedIn.value = true
        
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "Autenticação",
                    message = "Jogador $trimmedUser entrou no servidor $world com sucesso."
                )
            )
        }
        return true
    }

    fun tryRegister(username: String, password: CharSequence, world: String): Boolean {
        _loginError.value = null
        val trimmedUser = username.trim()
        if (trimmedUser.isBlank() || password.isEmpty()) {
            _loginError.value = "Preencha todos os campos."
            return false
        }
        if (trimmedUser.length < 3) {
            _loginError.value = "O nome de jogador deve ter pelo menos 3 caracteres."
            return false
        }
        if (password.length < 4) {
            _loginError.value = "A senha deve ter pelo menos 4 caracteres."
            return false
        }
        
        val userKey = "user_$trimmedUser"
        if (sharedPrefs.contains(userKey)) {
            _loginError.value = "O nome de jogador já está em uso."
            return false
        }
        
        // Save user
        sharedPrefs.edit()
            .putString(userKey, password.toString())
            .putString("world_$trimmedUser", world)
            .apply()
            
        // Log in immediately
        sharedPrefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("logged_in_user", trimmedUser)
            .putString("logged_in_world", world)
            .apply()
            
        _loggedInUser.value = trimmedUser
        _loggedInWorld.value = world
        _isLoggedIn.value = true
        
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "Autenticação",
                    message = "Novo jogador $trimmedUser criado e conectado ao $world."
                )
            )
        }
        return true
    }

    fun logout() {
        sharedPrefs.edit()
            .putBoolean("is_logged_in", false)
            .putString("logged_in_user", null)
            .apply()
            
        _isLoggedIn.value = false
        _loggedInUser.value = null
        _loginError.value = null
        
        // Stop any running bots on logout for security
        _isFarmBotActive.value = false
        _isBuildBotActive.value = false
        _isRecruitBotActive.value = false
    }

    fun setAutoBuildStrategy(strategy: String) {
        _autoBuildStrategy.value = strategy
        sharedPrefs.edit().putString("auto_build_strategy", strategy).apply()
        
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "BuildBot",
                    message = "Estratégia do Construtor Automático definida para: ${getStrategyLabel(strategy)}"
                )
            )
        }
    }

    fun setAutoBuildInfinite(enabled: Boolean) {
        _autoBuildInfinite.value = enabled
        sharedPrefs.edit().putBoolean("auto_build_infinite", enabled).apply()
        
        viewModelScope.launch {
            repository.insertLog(
                LogEvent(
                    tag = "BuildBot",
                    message = if (enabled) "Auto-Fila Infinito ATIVADO." else "Auto-Fila Infinito DESATIVADO."
                )
            )
        }
    }

    private fun getStrategyLabel(strategy: String): String {
        return when (strategy) {
            "balanced" -> "Equilibrado"
            "resources" -> "Foco em Recursos"
            "military" -> "Foco Militar/Muralha"
            else -> "Padrão"
        }
    }

    fun getPlannedBuildingLevel(type: String): Int {
        val maxLevelInQueue = buildQueue.value
            .filter { it.buildingType == type }
            .maxOfOrNull { it.targetLevel }
        if (maxLevelInQueue != null) {
            return maxLevelInQueue
        }
        return when (type) {
            "hq" -> 1
            "wood" -> 10
            "clay" -> 10
            "iron" -> 8
            "barracks" -> 3
            "wall" -> 2
            else -> 1
        }
    }

    private suspend fun triggerAutoPreenchimento() {
        val strategy = _autoBuildStrategy.value
        val buildingTypes = listOf("wood", "clay", "iron", "barracks", "wall", "hq")
        val levels = buildingTypes.associateWith { getPlannedBuildingLevel(it) }
        
        val chosenType = when (strategy) {
            "resources" -> {
                val prodTypes = listOf("wood", "clay", "iron")
                val lowestProd = prodTypes.minByOrNull { levels[it] ?: 0 } ?: "wood"
                val lowestLevel = levels[lowestProd] ?: 0
                if (lowestLevel >= 30) {
                    val secondaryTypes = listOf("barracks", "wall", "hq")
                    secondaryTypes.minByOrNull { levels[it] ?: 0 } ?: "hq"
                } else {
                    lowestProd
                }
            }
            "military" -> {
                val milTypes = listOf("barracks", "wall", "hq")
                val lowestMil = milTypes.minByOrNull { levels[it] ?: 0 } ?: "wall"
                val lowestLevel = levels[lowestMil] ?: 0
                if (lowestLevel >= 20) {
                    val secondaryTypes = listOf("wood", "clay", "iron")
                    secondaryTypes.minByOrNull { levels[it] ?: 0 } ?: "wood"
                } else {
                    lowestMil
                }
            }
            else -> { // balanced
                buildingTypes.minByOrNull { levels[it] ?: 0 } ?: "wood"
            }
        }
        
        val nextLevel = (levels[chosenType] ?: 0) + 1
        val maxSimLevel = when (chosenType) {
            "wood", "clay", "iron" -> 30
            "hq" -> 25
            "barracks", "wall" -> 20
            else -> 20
        }
        
        if (nextLevel > maxSimLevel) {
            val alternativeType = buildingTypes.filter { (levels[it] ?: 0) < maxSimLevel }.minByOrNull { levels[it] ?: 0 }
            if (alternativeType != null) {
                val altNextLevel = (levels[alternativeType] ?: 0) + 1
                addBuildingToQueueInternal(alternativeType, altNextLevel)
            }
            return
        }
        
        addBuildingToQueueInternal(chosenType, nextLevel)
    }

    private suspend fun addBuildingToQueueInternal(type: String, level: Int) {
        val name = when (type) {
            "hq" -> "Edifício Principal"
            "wood" -> "Bosque (Madeira)"
            "clay" -> "Poço de Argila"
            "iron" -> "Mina de Ferro"
            "barracks" -> "Quartel"
            "wall" -> "Muralha"
            else -> "Armazém"
        }
        val woodC = level * 35
        val clayC = level * 32
        val ironC = level * 28
        val dur = level * 5

        val item = BuildQueueItem(
            buildingName = name,
            buildingType = type,
            targetLevel = level,
            woodCost = woodC,
            clayCost = clayC,
            ironCost = ironC,
            durationSeconds = dur
        )
        repository.insertQueueItem(item)
        repository.insertLog(
            LogEvent(
                tag = "BuildBot",
                message = "Construtor Automático inseriu auto-upgrade: $name Nível $level",
                detail = "Próxima tarefa escolhida pela estratégia."
            )
        )
    }
}
