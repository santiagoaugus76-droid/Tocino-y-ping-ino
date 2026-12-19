package com.example.game

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(
    private val audio: RetroAudio,
    private val onResult: (LevelId, Boolean, RankGrade, Float, Int) -> Unit
) {
    var level: LevelId = LevelId.TAQUEROS
        private set
    var phase: GamePhase = GamePhase.INTRO
        private set

    val player = PlayerState()
    val boss = BossState()
    val club = ClubInfiltrationState()
    val bullets = mutableListOf<PlayerBullet>()
    val hazards = mutableListOf<Hazard>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()

    var scrollOffset: Float = 0f
        private set
    var screenShake: Float = 0f
        private set
    var hitstopTimer: Float = 0f
        private set
    var elapsedSec: Float = 0f
        private set
    var introTimer: Float = 0f
        private set
    var parriesLanded: Int = 0
        private set
    var chaseProgress: Float = 0f
        private set
    var frameTick: Long = 0L
        private set
    var finalRank: RankGrade = RankGrade.A
        private set

    private var nextId = 1L
    private var lastJumpPressed = false
    private var lastDashPressed = false
    private var lastExPressed = false
    private val introDuration = 4.2f
    private val chaseDuration = 68f
    private val maliceDuration = 58f
    private val tienditaDuration = 64f
    private val storeCinematicDuration = 3.8f
    private var storeCinematicTimer = 0f
    private val defeatCinematicDuration = 2.6f
    private var defeatCinematicTimer = 0f
    private var activePowers: Set<PowerUpKind> = emptySet()
    private var localRelayEnabled: Boolean = false
    private var tocinoCostume: CostumeKind = CostumeKind.CLASSIC
    private var pinguinoCostume: CostumeKind = CostumeKind.CLASSIC
    var clubCameraX: Float = 0f
        private set

    private fun costumeFor(hero: HeroKind): CostumeKind =
        if (hero == HeroKind.TOCINO) tocinoCostume else pinguinoCostume

    fun startLevel(
        levelId: LevelId,
        initialLeader: HeroKind,
        equippedPowers: Set<PowerUpKind> = emptySet(),
        localRelayMode: Boolean = false,
        tocinoCostume: CostumeKind = CostumeKind.CLASSIC,
        pinguinoCostume: CostumeKind = CostumeKind.CLASSIC
    ) {
        level = levelId
        activePowers = equippedPowers
        localRelayEnabled = localRelayMode
        this.tocinoCostume = tocinoCostume
        this.pinguinoCostume = pinguinoCostume
        phase = GamePhase.INTRO
        bullets.clear()
        hazards.clear()
        particles.clear()
        floatingTexts.clear()

        scrollOffset = 0f
        screenShake = 0f
        hitstopTimer = 0f
        elapsedSec = 0f
        introTimer = 0f
        storeCinematicTimer = 0f
        defeatCinematicTimer = 0f
        parriesLanded = 0
        chaseProgress = 0f
        finalRank = RankGrade.A
        lastJumpPressed = false
        lastDashPressed = false
        lastExPressed = false

        player.apply {
            x = if (levelId.isChase) 460f else 250f
            y = GROUND_Y
            vx = 0f
            vy = 0f
            onGround = true
            ducking = false
            facing = if (levelId.isChase) -1f else 1f
            maxHp = if (PowerUpKind.EXTRA_HEART in activePowers) 5 else 4
            hp = maxHp
            invulnTimer = 0f
            dashTimer = 0f
            dashCooldown = 0f
            fireCooldown = 0f
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            parryWindowTimer = 0f
            canParryMidAir = false
            shieldActive = false
            shieldEnergy = 100f
            shieldBreakTimer = 0f
            shieldFlashTimer = 0f
            landSquashTimer = 0f
            jumpStretchTimer = 0f
            superMeter = if (PowerUpKind.SUPER_START in activePowers) 50f else 0f
            animTime = 0f
            swapPuffTimer = 0f
            leader = initialLeader
            partnerX = if (levelId.isChase) x + 98f else x - 92f
            partnerY = GROUND_Y
            partnerVx = 0f
            partnerVy = 0f
            partnerOnGround = true
            partnerFacing = facing
            partnerDucking = false
            partnerShieldActive = false
            partnerMaxHp = maxHp
            partnerHp = maxHp
            partnerInvulnTimer = 0f
            partnerJumpCooldown = 0f
            partnerMoveTargetX = partnerX
            partnerMoveTimer = 0.6f
            partnerFireTimer = 0.35f
            buffSpeedTimer = 0f
            buffJumpTimer = 0f
            buffDamageTimer = 0f
            buffInvulnTimer = 0f
            activeBuffLabel = ""
            trailX1 = x
            trailY1 = y
            trailX2 = x
            trailY2 = y
        }

        clubCameraX = 0f
        if (levelId.isInfiltration) {
            club.worldX = 185f
            club.hasVipPass = false
            club.hasTunnelLever = false
            club.hiddenInCrowd = false
            club.hiddenBehindCrate = false
            club.insideTunnel = false
            club.onLadder = false
            club.stealthAlert = 0f
            club.hatchOpenProgress = 0f
            club.bottleTimer = 0f
            club.steamTimer = 0f
            club.guards.clear()
            club.guards.addAll(
                listOf(
                    // Guardarropa guard patrolling around wooden crates
                    ClubGuard(id = 1, x = 1210f, floorY = CLUB_MAIN_FLOOR_Y, minX = 990f, maxX = 1430f, speed = 105f, facing = -1f, beamRange = 260f),
                    // Salón VIP floor guard
                    ClubGuard(id = 2, x = 2180f, floorY = CLUB_MAIN_FLOOR_Y, minX = 1750f, maxX = 2500f, speed = 125f, facing = -1f, beamRange = 270f),
                    // Salón VIP elevated catwalk guard watching the lever!
                    ClubGuard(id = 3, x = 2240f, floorY = 394f, minX = 2005f, maxX = 2325f, speed = 82f, facing = -1f, beamRange = 215f),
                    // Bodega de Control guard sweeping near the key pipes
                    ClubGuard(id = 4, x = 3290f, floorY = CLUB_MAIN_FLOOR_Y, minX = 2900f, maxX = 3530f, speed = 135f, facing = -1f, beamRange = 280f),
                    // Corredor Secreto final guard protecting the VIP door
                    ClubGuard(id = 5, x = 4230f, floorY = CLUB_MAIN_FLOOR_Y, minX = 3940f, maxX = 4340f, speed = 120f, facing = -1f, beamRange = 255f)
                )
            )
            player.x = 185f
            player.y = CLUB_MAIN_FLOOR_Y
            player.partnerX = 125f
            player.partnerY = CLUB_MAIN_FLOOR_Y
            player.facing = 1f
            player.onGround = true
        }

        boss.apply {
            hp = when (levelId) {
                LevelId.TAQUEROS -> 620f
                LevelId.MAMA_TOPE -> 700f
                LevelId.CHATALIXIS -> 100f
                LevelId.PIROTECNIA -> 660f
                LevelId.TIENDITA -> 100f
                LevelId.HORMIGAS -> 720f
                LevelId.ABUELITA_MALICE -> 100f
                LevelId.CLUB_MAMITAS -> 100f
                LevelId.LA_LLORONA -> 740f
                LevelId.CHARRO_NEGRO -> 780f
                LevelId.DUELO_SEPTIEMBRE -> 680f
            }
            maxHp = hp
            baseX = 1020f
            x = 1020f
            y = GROUND_Y
            phaseTwo = false
            phaseNumber = 1
            hitFlash = 0f
            attackTimer = 0.85f
            attackStep = 0
            animTime = 0f
            telegraphTimer = 0f
            telegraphLabel = ""
            slamming = false
            slamTargetX = 480f
            apprenticeX = 1145f
            apprenticeVisible = false
            phaseBurstTimer = 0f
            defeatProgress = 0f
            dogChaseX = 165f
            dogLungeTimer = 0f
            dogStunTimer = 0f
            dogMouthOpen = 0f
            dogLunging = false
            errandStage = ErrandStage.OUTBOUND
            money = 50
            hasCocaCola = false
            storeCinematicProgress = 0f
            motoWheelie = 0f
        }

        if (levelId == LevelId.TIENDITA) {
            audio.playMotoRev()
        } else {
            audio.playIntroBell()
        }
    }

    fun skipCinematic() {
        when (phase) {
            GamePhase.INTRO -> {
                introTimer = introDuration
                phase = GamePhase.ACTIVE
                if (level == LevelId.TIENDITA) audio.playMotoRev()
            }
            GamePhase.STORE_CINEMATIC -> {
                finishStoreCinematic()
            }
            else -> Unit
        }
    }

    private fun finishStoreCinematic() {
        boss.errandStage = ErrandStage.RETURN
        boss.hasCocaCola = true
        boss.storeCinematicProgress = 1f
        boss.phaseNumber = 3
        boss.telegraphTimer = 1.4f
        boss.telegraphLabel = "¡A CASA CON LA COCA!"
        chaseProgress = 0.52f
        hazards.clear()
        phase = GamePhase.ACTIVE
        audio.playMotoRev()
        spawnDustBurst(player.x, player.y - 60f, count = 18, colorArgb = 0xFFE63946)
    }

    fun pause() {
        if (phase == GamePhase.ACTIVE) phase = GamePhase.PAUSED
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) phase = GamePhase.ACTIVE
    }

    fun consumeSnack(snack: SnackKind): Boolean {
        if (phase != GamePhase.ACTIVE) return false
        when (snack) {
            SnackKind.CHETOS -> {
                player.buffDamageTimer = max(player.buffDamageTimer, snack.durationSec)
                spawnDustBurst(player.x, player.y - 52f, count = 14, colorArgb = 0xFFFF5722)
            }
            SnackKind.COCA_COLA -> {
                player.buffSpeedTimer = max(player.buffSpeedTimer, snack.durationSec)
                player.shieldEnergy = 100f
                player.shieldBreakTimer = 0f
                spawnDustBurst(player.x, player.y - 52f, count = 14, colorArgb = 0xFFDC2626)
            }
            SnackKind.GOMITAS -> {
                player.buffJumpTimer = max(player.buffJumpTimer, snack.durationSec)
                spawnDustBurst(player.x, player.y - 52f, count = 14, colorArgb = 0xFFEC4899)
            }
            SnackKind.CHOCOLATE -> {
                player.hp = min(player.maxHp, player.hp + 1)
                if (player.partnerHp > 0) {
                    player.partnerHp = min(player.partnerMaxHp, player.partnerHp + 1)
                }
                spawnDustBurst(player.x, player.y - 52f, count = 16, colorArgb = 0xFF78350F)
            }
            SnackKind.TAKIS -> {
                player.superMeter = min(100f, player.superMeter + 55f)
                player.buffDamageTimer = max(player.buffDamageTimer, 6f)
                spawnDustBurst(player.x, player.y - 52f, count = 16, colorArgb = 0xFF9333EA)
            }
            SnackKind.MAZAPAN -> {
                player.buffInvulnTimer = max(player.buffInvulnTimer, snack.durationSec)
                player.invulnTimer = max(player.invulnTimer, snack.durationSec)
                spawnDustBurst(player.x, player.y - 52f, count = 14, colorArgb = 0xFFFDE68A)
            }
            SnackKind.ELOTE -> {
                player.shieldEnergy = 100f
                player.shieldBreakTimer = 0f
                player.buffSpeedTimer = max(player.buffSpeedTimer, 6f)
                player.buffDamageTimer = max(player.buffDamageTimer, snack.durationSec)
                spawnDustBurst(player.x, player.y - 52f, count = 14, colorArgb = 0xFFEAB308)
            }
            SnackKind.PALETA_PAYASO -> {
                player.hp = player.maxHp
                if (player.partnerHp <= 0) {
                    player.partnerHp = (player.partnerMaxHp / 2).coerceAtLeast(1)
                    player.partnerX = (player.x - player.facing * 72f).coerceIn(70f, 1080f)
                    player.partnerY = GROUND_Y
                    player.partnerInvulnTimer = 1.6f
                    addFloatingText("¡REVIVIÓ!", player.partnerX, player.partnerY - 110f, 0xFF4ADE80)
                } else {
                    player.partnerHp = player.partnerMaxHp
                }
                spawnDustBurst(player.x, player.y - 52f, count = 18, colorArgb = 0xFF38BDF8)
            }
            SnackKind.GANSITO -> {
                player.hp = min(player.maxHp, player.hp + 1)
                player.superMeter = 100f
                spawnDustBurst(player.x, player.y - 52f, count = 16, colorArgb = 0xFFF43F5E)
            }
            SnackKind.JARRITOS -> {
                player.buffSpeedTimer = max(player.buffSpeedTimer, snack.durationSec)
                player.buffJumpTimer = max(player.buffJumpTimer, snack.durationSec)
                spawnDustBurst(player.x, player.y - 52f, count = 14, colorArgb = 0xFFF97316)
            }
        }
        audio.playVictory()
        addFloatingText(snack.buffLabel, player.x, player.y - 122f, snack.accentArgb)
        updateActiveBuffLabel()
        return true
    }

    private fun updateActiveBuffLabel() {
        val tags = mutableListOf<String>()
        if (player.buffInvulnTimer > 0f) tags.add("🛡 ${player.buffInvulnTimer.toInt() + 1}s")
        if (player.buffDamageTimer > 0f) tags.add("🔥 ${player.buffDamageTimer.toInt() + 1}s")
        if (player.buffSpeedTimer > 0f) tags.add("⚡ ${player.buffSpeedTimer.toInt() + 1}s")
        if (player.buffJumpTimer > 0f) tags.add("🦘 ${player.buffJumpTimer.toInt() + 1}s")
        player.activeBuffLabel = tags.joinToString(" · ")
    }

    fun swapDuo() {
        if (phase != GamePhase.ACTIVE && phase != GamePhase.INTRO) return
        if (!level.isInfiltration && level != LevelId.DUELO_SEPTIEMBRE && player.partnerHp <= 0) {
            addFloatingText("¡COMPA K.O.!", player.x, player.y - 108f, 0xFFFF4D6D)
            return
        }
        player.leader = if (player.leader == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
        if (!level.isInfiltration && level != LevelId.DUELO_SEPTIEMBRE) {
            val tmpHp = player.hp
            val tmpMax = player.maxHp
            val tmpInv = player.invulnTimer
            val tmpX = player.x
            val tmpY = player.y
            val tmpVx = player.vx
            val tmpVy = player.vy
            player.hp = player.partnerHp
            player.maxHp = player.partnerMaxHp
            player.invulnTimer = player.partnerInvulnTimer
            player.x = player.partnerX
            player.y = player.partnerY
            player.vx = player.partnerVx
            player.vy = player.partnerVy
            player.onGround = player.y >= GROUND_Y - 1f
            player.partnerHp = tmpHp
            player.partnerMaxHp = tmpMax
            player.partnerInvulnTimer = tmpInv
            player.partnerX = tmpX
            player.partnerY = tmpY
            player.partnerVx = tmpVx
            player.partnerVy = tmpVy
            player.partnerOnGround = tmpY >= GROUND_Y - 1f
        }
        player.swapPuffTimer = 0.28f
        audio.playSwap()
        spawnDustBurst(player.x, player.y - 45f, count = 10, colorArgb = 0xFFF6E7C6)
        addFloatingText(
            text = if (player.leader == HeroKind.TOCINO) "¡TOCINO!" else "¡PINGÜINO!",
            x = player.x,
            y = player.y - 108f,
            colorArgb = if (player.leader == HeroKind.TOCINO) 0xFFE7AA2F else 0xFF81B2A2
        )
    }

    fun step(rawDt: Float, input: InputState) {
        val dt = rawDt.coerceIn(0f, 0.04f)
        frameTick++

        if (phase == GamePhase.PAUSED) return

        // Update screen shake decay regardless of hitstop
        screenShake = max(0f, screenShake - dt * 42f)

        // Update particles & floating texts even during victory/defeat
        updateParticles(dt)
        updateFloatingTexts(dt)

        if (phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT) {
            player.animTime += dt
            boss.animTime += dt
            return
        }

        if (phase == GamePhase.BOSS_DEFEAT_CINEMATIC) {
            defeatCinematicTimer += dt
            boss.defeatProgress = (defeatCinematicTimer / defeatCinematicDuration).coerceIn(0f, 1f)
            player.animTime += dt * 1.15f
            boss.animTime += dt * 1.25f
            if (Random.nextFloat() < 0.35f) {
                val cols = listOf(0xFFFFD166L, 0xFFFF4D94L, 0xFF4BD1B4L, 0xFFF04E45L, 0xFFFFFFFFL)
                val bx = if (level.isChase) player.x else boss.x + (Random.nextFloat() - 0.5f) * 180f
                val by = GROUND_Y - 120f - Random.nextFloat() * 180f
                spawnDustBurst(bx, by, count = 4, colorArgb = cols[Random.nextInt(cols.size)])
            }
            if (defeatCinematicTimer >= defeatCinematicDuration) {
                phase = GamePhase.VICTORY
                audio.playVictory()
                onResult(level, true, finalRank, elapsedSec, parriesLanded)
            }
            return
        }

        if (phase == GamePhase.STORE_CINEMATIC) {
            storeCinematicTimer += dt
            boss.storeCinematicProgress = (storeCinematicTimer / storeCinematicDuration).coerceIn(0f, 1f)
            player.animTime += dt * 1.1f
            boss.animTime += dt
            if (storeCinematicTimer >= storeCinematicDuration) {
                finishStoreCinematic()
            }
            return
        }

        if (phase == GamePhase.INTRO) {
            introTimer += dt
            player.animTime += dt * 1.15f
            boss.animTime += dt * 1.15f
            if (level.isChase) scrollOffset += dt * 210f
            if (introTimer >= introDuration) {
                phase = GamePhase.ACTIVE
            }
            return
        }

        // Hitstop freeze for juicy Cuphead parry/KO impact
        if (hitstopTimer > 0f) {
            hitstopTimer = max(0f, hitstopTimer - dt)
            return
        }

        elapsedSec += dt
        player.animTime += dt
        boss.animTime += dt
        boss.hitFlash = max(0f, boss.hitFlash - dt * 5f)
        boss.telegraphTimer = max(0f, boss.telegraphTimer - dt)
        boss.phaseBurstTimer = max(0f, boss.phaseBurstTimer - dt)

        val jumpJustPressed = input.jumpPressed && !lastJumpPressed
        val dashJustPressed = input.dashPressed && !lastDashPressed
        val exJustPressed = input.exPressed && !lastExPressed
        lastJumpPressed = input.jumpPressed
        lastDashPressed = input.dashPressed
        lastExPressed = input.exPressed

        if (level.isInfiltration) {
            updateClubInfiltration(dt, input, jumpJustPressed, dashJustPressed)
        } else {
            player.buffSpeedTimer = max(0f, player.buffSpeedTimer - dt)
            player.buffJumpTimer = max(0f, player.buffJumpTimer - dt)
            player.buffDamageTimer = max(0f, player.buffDamageTimer - dt)
            player.buffInvulnTimer = max(0f, player.buffInvulnTimer - dt)
            updateActiveBuffLabel()

            updatePlayer(dt, input, jumpJustPressed, dashJustPressed, exJustPressed)
            if (level != LevelId.DUELO_SEPTIEMBRE && player.partnerHp > 0) {
                updatePartnerAi(dt)
            }

            when (level) {
                LevelId.TAQUEROS -> updateTaquerosBoss(dt)
                LevelId.MAMA_TOPE -> updateMamaTopeBoss(dt)
                LevelId.CHATALIXIS -> updateChatalixisChase(dt)
                LevelId.PIROTECNIA -> updatePirotecniaBoss(dt)
                LevelId.TIENDITA -> updateTienditaMission(dt)
                LevelId.HORMIGAS -> updateHormigasBoss(dt)
                LevelId.ABUELITA_MALICE -> updateAbuelitaMaliceChase(dt)
                LevelId.CLUB_MAMITAS -> Unit
                LevelId.LA_LLORONA -> updateLaLloronaBoss(dt)
                LevelId.CHARRO_NEGRO -> updateCharroNegroBoss(dt)
                LevelId.DUELO_SEPTIEMBRE -> updateSeptiembreDuel(dt)
            }
        }

        updateBullets(dt)
        updateHazards(dt)
    }

    private fun updatePlayer(
        dt: Float,
        input: InputState,
        jumpJustPressed: Boolean,
        dashJustPressed: Boolean,
        exJustPressed: Boolean
    ) {
        player.invulnTimer = max(0f, player.invulnTimer - dt)
        player.dashCooldown = max(0f, player.dashCooldown - dt)
        player.fireCooldown = max(0f, player.fireCooldown - dt)
        player.parryWindowTimer = max(0f, player.parryWindowTimer - dt)
        player.swapPuffTimer = max(0f, player.swapPuffTimer - dt)
        player.shieldFlashTimer = max(0f, player.shieldFlashTimer - dt)
        player.landSquashTimer = max(0f, player.landSquashTimer - dt)
        player.jumpStretchTimer = max(0f, player.jumpStretchTimer - dt)
        // Smooth motion afterimage coordinates for dash & jump polish
        player.trailX2 += (player.trailX1 - player.trailX2) * min(1f, dt * 16f)
        player.trailY2 += (player.trailY1 - player.trailY2) * min(1f, dt * 16f)
        player.trailX1 += (player.x - player.trailX1) * min(1f, dt * 22f)
        player.trailY1 += (player.y - player.trailY1) * min(1f, dt * 22f)
        val leadCostume = costumeFor(player.leader)
        val turboShield = PowerUpKind.TURBO_SHIELD in activePowers || leadCostume == CostumeKind.PUG
        if (player.shieldBreakTimer > 0f) {
            player.shieldBreakTimer = max(0f, player.shieldBreakTimer - dt)
            player.shieldActive = false
            player.shieldEnergy = min(100f, player.shieldEnergy + (if (turboShield) 32f else 20f) * dt)
        } else if (input.shieldHeld && player.shieldEnergy > 2f && player.dashTimer <= 0f) {
            player.shieldActive = true
            player.shieldEnergy = max(0f, player.shieldEnergy - (if (turboShield) 13f else 22f) * dt)
            if (player.shieldEnergy <= 0f) {
                player.shieldActive = false
                player.shieldBreakTimer = if (turboShield) 1.0f else 1.6f
                audio.playShieldBreak()
                spawnDustBurst(player.x, player.y - 50f, count = 12, colorArgb = 0xFF7CE8FF)
                addFloatingText("¡ROTO!", player.x, player.y - 108f, 0xFFFF4D6D)
            }
        } else {
            player.shieldActive = false
            player.shieldEnergy = min(100f, player.shieldEnergy + (if (turboShield) 54f else 34f) * dt)
        }

        if (player.onGround) {
            player.coyoteTimer = 0.11f
            player.canParryMidAir = false
        } else {
            player.coyoteTimer = max(0f, player.coyoteTimer - dt)
        }

        if (jumpJustPressed) {
            if (!player.onGround && player.coyoteTimer <= 0f) {
                // Mid-air tap = Cuphead Parry!
                player.parryWindowTimer = 0.24f
                player.canParryMidAir = true
                spawnDustBurst(player.x, player.y - 44f, count = 5, colorArgb = 0xFFF25C9D)
            } else {
                player.jumpBufferTimer = 0.13f
            }
        } else {
            player.jumpBufferTimer = max(0f, player.jumpBufferTimer - dt)
        }

        // Dash trigger (Tokito Mist Breathing lowers dash cooldown!)
        if (dashJustPressed && player.dashCooldown <= 0f && player.dashTimer <= 0f) {
            player.dashTimer = 0.17f
            player.dashCooldown = if (leadCostume == CostumeKind.TOKITO) 0.34f else 0.52f
            player.invulnTimer = max(player.invulnTimer, 0.22f)
            player.dashDir = when {
                abs(input.moveX) > 0.15f -> if (input.moveX > 0f) 1f else -1f
                level.isChase -> 1f
                else -> 1f
            }
            audio.playDash()
            spawnDustBurst(player.x, player.y - 36f, count = 9, colorArgb = 0xFFEAD3A3)
        }

        if (player.dashTimer > 0f) {
            player.dashTimer = max(0f, player.dashTimer - dt)
            player.vx = player.dashDir * 820f
            player.vy = 0f
            if (Random.nextFloat() < 0.65f) {
                particles.add(
                    Particle(
                        x = player.x - player.dashDir * 18f,
                        y = player.y - Random.nextFloat() * 58f,
                        vx = -player.dashDir * 90f,
                        vy = Random.nextFloat() * -40f,
                        size = 8f + Random.nextFloat() * 10f,
                        colorArgb = 0xFFF6E7C6,
                        maxAge = 0.24f,
                        gravity = -30f
                    )
                )
            }
        } else {
            var moveSpeed = 385f
            if (leadCostume == CostumeKind.TOKITO) moveSpeed *= 1.14f
            if (player.buffSpeedTimer > 0f) moveSpeed *= 1.28f
            player.ducking = input.duck && player.onGround
            player.vx = if (player.ducking) input.moveX * moveSpeed * 0.28f else input.moveX * moveSpeed
            if (abs(input.moveX) > 0.15f && !level.isChase) {
                player.facing = if (input.moveX >= 0f) 1f else -1f
            } else if (level.isChase) {
                player.facing = -1f // Aim back at Chatalixis!
            } else {
                player.facing = 1f
            }

            if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
                var jumpVel = -805f
                if (leadCostume == CostumeKind.DINO_PAJAMA) jumpVel = -885f
                if (player.buffJumpTimer > 0f) jumpVel *= 1.15f
                player.vy = jumpVel
                player.onGround = false
                player.coyoteTimer = 0f
                player.jumpBufferTimer = 0f
                player.ducking = false
                player.jumpStretchTimer = 0.22f
                audio.playJump()
                spawnDustBurst(player.x, GROUND_Y - 6f, count = 7, colorArgb = stageDustColor())
            }

            // Variable jump height cut when button released early
            if (!input.jumpHeld && player.vy < -280f) {
                player.vy *= 0.86f
            }

            player.vy += 2080f * dt
        }

        player.x += player.vx * dt
        player.y += player.vy * dt

        val minX = when {
            level.isInfiltration -> 140f
            level.isChase -> max(265f, boss.dogChaseX + 120f)
            else -> 66f
        }
        val maxX = when {
            level.isInfiltration -> 640f
            level.isChase -> 1110f
            else -> 820f
        }
        player.x = player.x.coerceIn(minX, maxX)

        if (player.y >= GROUND_Y) {
            if (!player.onGround && player.vy > 220f) {
                player.landSquashTimer = 0.18f
                spawnDustBurst(player.x, GROUND_Y - 4f, count = 5, colorArgb = stageDustColor())
            }
            player.y = GROUND_Y
            player.vy = 0f
            player.onGround = true
        }

        // Running stage-matched dust / ember foot puffs
        if (player.onGround && abs(player.vx) > 120f && (frameTick % 7L == 0L)) {
            particles.add(
                Particle(
                    x = player.x - player.facing * 14f,
                    y = GROUND_Y - 6f,
                    vx = -player.facing * (40f + Random.nextFloat() * 45f),
                    vy = -25f - Random.nextFloat() * 35f,
                    size = 6f + Random.nextFloat() * 5f,
                    colorArgb = stageDustColor(),
                    maxAge = 0.24f,
                    gravity = 40f
                )
            )
        }

        // Partner moves completely autonomously inside updatePartnerAi()!

        // Shooting! (Pause auto-shooting while shielding, or allow firing when shield is down)
        if (input.shootHeld && !player.shieldActive && player.fireCooldown <= 0f) {
            fireLeaderShot()
            var baseCd = if (player.leader == HeroKind.TOCINO) 0.135f else 0.115f
            if (leadCostume == CostumeKind.HATSUNE_MIKU) baseCd *= 0.88f
            player.fireCooldown = if (PowerUpKind.RAPID_FIRE in activePowers) baseCd * 0.75f else baseCd
        }

        // EX Super attack when meter == 100
        if (exJustPressed && player.superMeter >= 100f) {
            fireExSuper()
        }
    }

    private fun updatePartnerAi(dt: Float) {
        val partnerKind = if (player.leader == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
        val pCostume = costumeFor(partnerKind)
        player.partnerInvulnTimer = max(0f, player.partnerInvulnTimer - dt)
        player.partnerJumpCooldown = max(0f, player.partnerJumpCooldown - dt)
        player.partnerMoveTimer -= dt

        val minX = if (level.isChase) max(280f, boss.dogChaseX + 125f) else 72f
        val maxX = if (level.isChase) 1110f else 805f

        // Choose an independent tactical X target spaced away from the player
        if (player.partnerMoveTimer <= 0f) {
            player.partnerMoveTimer = 1.1f + Random.nextFloat() * 1.4f
            val offset = if (Random.nextBoolean()) -120f - Random.nextFloat() * 120f else 95f + Random.nextFloat() * 130f
            val rawTarget = (player.x + offset).coerceIn(minX, maxX)
            player.partnerMoveTargetX = if (abs(rawTarget - player.x) < 62f) {
                if (player.x < 420f) (player.x + 130f).coerceIn(minX, maxX) else (player.x - 130f).coerceIn(minX, maxX)
            } else rawTarget
        }

        // Scan incoming hazards for autonomous dodging (jump / duck / shield!)
        var shouldJump = false
        var shouldDuck = false
        var shouldShield = false
        var dodgeAwayDir = 0f
        for (h in hazards) {
            if (h.telegraphTime > 0f) continue
            val dx = h.x - player.partnerX
            val distX = abs(dx)
            if (distX < 225f) {
                val headingToward = (dx > 0f && h.vx < -40f) || (dx < 0f && h.vx > 40f) || abs(h.vx) < 40f
                if (headingToward) {
                    val hBottom = h.y + h.height * 0.5f
                    if (h.y > GROUND_Y - 125f && hBottom >= GROUND_Y - 68f) {
                        shouldJump = true
                        if (distX < 110f && h.parryable) shouldShield = true
                    } else if (h.y in (GROUND_Y - 165f)..(GROUND_Y - 72f)) {
                        shouldDuck = true
                    }
                    if (distX < 92f && abs(h.y - (player.partnerY - 48f)) < 70f) {
                        shouldShield = true
                        dodgeAwayDir = if (dx >= 0f) -1f else 1f
                    }
                }
            }
        }

        player.partnerShieldActive = shouldShield && !shouldJump && player.partnerOnGround
        player.partnerDucking = shouldDuck && !player.partnerShieldActive && player.partnerOnGround

        var moveSpeed = if (pCostume == CostumeKind.TOKITO) 335f else 290f
        if (player.partnerDucking) moveSpeed *= 0.35f
        val desiredDir = when {
            dodgeAwayDir != 0f -> dodgeAwayDir
            abs(player.partnerMoveTargetX - player.partnerX) > 22f ->
                if (player.partnerMoveTargetX > player.partnerX) 1f else -1f
            else -> 0f
        }
        player.partnerVx = desiredDir * moveSpeed
        player.partnerFacing = if (level.isChase) -1f else 1f

        if (shouldJump && player.partnerOnGround && player.partnerJumpCooldown <= 0f) {
            player.partnerVy = if (pCostume == CostumeKind.DINO_PAJAMA) -845f else -780f
            player.partnerOnGround = false
            player.partnerJumpCooldown = 0.62f
        }
        player.partnerVy += 2080f * dt
        player.partnerX = (player.partnerX + player.partnerVx * dt).coerceIn(minX, maxX)
        player.partnerY += player.partnerVy * dt
        if (player.partnerY >= GROUND_Y) {
            player.partnerY = GROUND_Y
            player.partnerVy = 0f
            player.partnerOnGround = true
        }

        // Autonomous attack shots targeting boss or pursuer!
        player.partnerFireTimer -= dt
        if (player.partnerFireTimer <= 0f && !player.partnerShieldActive) {
            val baseCd = if (pCostume == CostumeKind.HATSUNE_MIKU) 0.34f else 0.42f
            player.partnerFireTimer = baseCd + Random.nextFloat() * 0.14f
            val dir = if (level.isChase) -1f else 1f
            val dmgMult = when (pCostume) {
                CostumeKind.GOKU -> 1.22f
                CostumeKind.TANJIRO -> 1.18f
                else -> 1f
            }
            val bKind = if (level == LevelId.PIROTECNIA || level == LevelId.HORMIGAS) {
                BulletKind.SPARKLER_SHOT
            } else {
                BulletKind.PARTNER_DOT
            }
            val muzzleY = if (player.partnerDucking) player.partnerY - 26f else player.partnerY - 40f
            bullets.add(
                PlayerBullet(
                    id = nextId++,
                    x = player.partnerX + dir * 24f,
                    y = muzzleY,
                    vx = dir * 920f,
                    vy = (Random.nextFloat() - 0.5f) * 40f,
                    radius = 7.5f,
                    damage = 1.9f * dmgMult,
                    kind = bKind
                )
            )
        }
    }

    private fun fireLeaderShot() {
        val dir = if (level.isChase) -1f else 1f
        val muzzleY = if (player.ducking) player.y - 26f else player.y - 46f
        val muzzleX = player.x + dir * 32f
        val leadCostume = costumeFor(player.leader)
        var dmgMult = when (leadCostume) {
            CostumeKind.GOKU -> 1.18f
            CostumeKind.TANJIRO -> 1.15f
            else -> 1f
        }
        if (player.buffDamageTimer > 0f) dmgMult *= 1.45f

        if (level == LevelId.PIROTECNIA || level == LevelId.HORMIGAS) {
            // In Plaza de la Pirotecnia & El Hormiguero, Tocino & Pingüino launch crackling chispitas!
            audio.playFireworkPop()
            bullets.add(
                PlayerBullet(
                    id = nextId++,
                    x = muzzleX,
                    y = muzzleY,
                    vx = dir * 1020f,
                    vy = (Random.nextFloat() - 0.5f) * 85f,
                    radius = 9f,
                    damage = 2.75f * dmgMult,
                    kind = BulletKind.SPARKLER_SHOT
                )
            )
        } else {
            audio.playShoot()
            if (player.leader == HeroKind.TOCINO) {
                bullets.add(
                    PlayerBullet(
                        id = nextId++,
                        x = muzzleX,
                        y = muzzleY,
                        vx = dir * 980f,
                        vy = (Random.nextFloat() - 0.5f) * 55f,
                        radius = 9f,
                        damage = 2.6f * dmgMult,
                        kind = BulletKind.PEPPER
                    )
                )
            } else {
                val spread = if ((nextId % 2L) == 0L) -28f else 28f
                bullets.add(
                    PlayerBullet(
                        id = nextId++,
                        x = muzzleX,
                        y = muzzleY,
                        vx = dir * 1060f,
                        vy = spread,
                        radius = 8f,
                        damage = 2.35f * dmgMult,
                        kind = BulletKind.ICICLE
                    )
                )
            }
        }

        particles.add(
            Particle(
                x = muzzleX,
                y = muzzleY,
                vx = dir * 110f,
                vy = (Random.nextFloat() - 0.5f) * 80f,
                size = 8f,
                colorArgb = if (level == LevelId.PIROTECNIA || level == LevelId.HORMIGAS) 0xFFFF4D94 else if (player.leader == HeroKind.TOCINO) 0xFFF7C948 else 0xFF7EC8D9,
                maxAge = 0.14f,
                gravity = 0f
            )
        )
    }

    private fun fireExSuper() {
        player.superMeter = 0f
        val dir = if (level.isChase) -1f else 1f
        hitstopTimer = 0.075f
        screenShake = 14f
        audio.playExSuper()

        val kind = when {
            level == LevelId.PIROTECNIA || level == LevelId.HORMIGAS -> BulletKind.EX_FIREWORK
            player.leader == HeroKind.TOCINO -> BulletKind.EX_BACON_WAVE
            else -> BulletKind.EX_SNOWBALL
        }
        val yOff = player.y - 54f
        repeat(3) { i ->
            bullets.add(
                PlayerBullet(
                    id = nextId++,
                    x = player.x + dir * (40f + i * 24f),
                    y = yOff + (i - 1) * 26f,
                    vx = dir * 860f,
                    vy = (i - 1) * 65f,
                    radius = 24f,
                    damage = 14f,
                    kind = kind,
                    life = 2.0f
                )
            )
        }
        addFloatingText(
            text = when {
                level == LevelId.HORMIGAS -> "¡COHETE HORMIGA!"
                level == LevelId.PIROTECNIA -> "¡MEGA COHETE!"
                player.leader == HeroKind.TOCINO -> "¡OLA CRUJIENTE!"
                else -> "¡VENTISCA POLAR!"
            },
            x = player.x,
            y = player.y - 118f,
            colorArgb = 0xFFF7C948
        )
    }

    // -------------------------------------------------------------------------
    // LEVEL 1: "Te dije que dorados ya no" (Taqueros)
    // -------------------------------------------------------------------------
    private fun updateTaquerosBoss(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.68f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.apprenticeVisible = true
            boss.phaseBurstTimer = 0.85f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡DORADOS EXTRA!"
            screenShake = 16f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 110f, count = 20, colorArgb = 0xFFE7AA2F)
            addFloatingText("¡FASE 2!", boss.x - 40f, boss.y - 210f, 0xFFC8322D)
        } else if (boss.phaseNumber == 2 && ratio <= 0.35f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡COMAL ARDIENDO!"
            screenShake = 20f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 110f, count = 24, colorArgb = 0xFFD63B22)
            addFloatingText("¡FASE FINAL!", boss.x - 60f, boss.y - 220f, 0xFFF7C948)
        }

        // Rhythmic vintage cartoon bobbing speeds up per phase
        val speedMul = when (boss.phaseNumber) {
            3 -> 3.0f
            2 -> 2.4f
            else -> 1.7f
        }
        boss.x = boss.baseX + sin(boss.animTime * speedMul) * 38f
        boss.y = GROUND_Y - abs(sin(boss.animTime * (speedMul * 0.9f))) * 20f
        if (boss.apprenticeVisible) {
            boss.apprenticeX = 1140f + cos(boss.animTime * (speedMul + 0.6f)) * 24f
        }

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            when (boss.phaseNumber) {
                1 -> when (step % 5) {
                    0 -> {
                        // Flying tacos dorados staggered volley
                        for (i in 0 until 2) {
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.TACO_DORADO,
                                    x = boss.x - 75f - i * 40f,
                                    y = if (i == 0) GROUND_Y - 46f else GROUND_Y - 148f,
                                    vx = -385f - i * 45f,
                                    vy = 0f,
                                    width = 68f,
                                    height = 38f
                                )
                            )
                        }
                        boss.attackTimer = 1.6f
                    }
                    1 -> {
                        // Parabolic red & green salsa shower
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = if (i % 2 == 0) HazardKind.SALSA_DROP_RED else HazardKind.SALSA_DROP_GREEN,
                                    x = boss.x - 60f,
                                    y = boss.y - 135f,
                                    vx = -290f - i * 115f,
                                    vy = -440f - i * 50f,
                                    width = 32f,
                                    height = 36f
                                )
                            )
                        }
                        boss.attackTimer = 1.55f
                    }
                    2 -> {
                        // NEW: Spicy sine-wave chilis!
                        boss.telegraphTimer = 0.45f
                        boss.telegraphLabel = "¡CHILES!"
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.CHILE_WAVE,
                                    x = boss.x - 50f + i * 110f,
                                    y = GROUND_Y - 105f - i * 35f,
                                    vx = -360f,
                                    vy = 0f,
                                    width = 58f,
                                    height = 32f,
                                    rotSpeed = 0f
                                )
                            )
                        }
                        boss.attackTimer = 1.5f
                    }
                    3 -> {
                        // Parryable pink lime!
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.LIME_PINK,
                                x = boss.x - 50f,
                                y = GROUND_Y - 130f,
                                vx = -305f,
                                vy = -210f,
                                width = 46f,
                                height = 46f,
                                parryable = true,
                                rotSpeed = 240f,
                                bouncesLeft = 3
                            )
                        )
                        boss.attackTimer = 1.3f
                    }
                    else -> {
                        // NEW: Boomerang taquero spatula!
                        boss.telegraphTimer = 0.45f
                        boss.telegraphLabel = "¡ESPÁTULA!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SPATULA_BOOMERANG,
                                x = boss.x - 70f,
                                y = GROUND_Y - 115f,
                                vx = -490f,
                                vy = 0f,
                                width = 82f,
                                height = 42f,
                                rotSpeed = 480f,
                                maxAge = 4.5f
                            )
                        )
                        audio.playBonk()
                        boss.attackTimer = 1.65f
                    }
                }
                2 -> when (step % 5) {
                    0 -> {
                        // Giant Trompo dash along the floor!
                        boss.telegraphTimer = 0.65f
                        boss.telegraphLabel = "¡TROMPO!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TROMPO_DASH,
                                x = boss.x - 60f,
                                y = GROUND_Y - 62f,
                                vx = -540f,
                                vy = 0f,
                                width = 82f,
                                height = 104f,
                                telegraphTime = 0.55f
                            )
                        )
                        audio.playBonk()
                        boss.attackTimer = 1.7f
                    }
                    1 -> {
                        // Apprentice throws tacos + pink radish
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TACO_DORADO,
                                x = boss.apprenticeX - 40f,
                                y = GROUND_Y - 48f,
                                vx = -465f,
                                vy = 0f,
                                width = 68f,
                                height = 38f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.RADISH_PINK,
                                x = boss.x - 40f,
                                y = GROUND_Y - 155f,
                                vx = -345f,
                                vy = -120f,
                                width = 48f,
                                height = 48f,
                                parryable = true,
                                rotSpeed = 280f,
                                bouncesLeft = 2
                            )
                        )
                        boss.attackTimer = 1.4f
                    }
                    2 -> {
                        // Rising salsa flame geysers with floor telegraph
                        repeat(3) { i ->
                            val fx = 180f + i * 240f + Random.nextFloat() * 90f
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.VOLCANO_FLAME,
                                    x = fx,
                                    y = GROUND_Y - 75f,
                                    vx = 0f,
                                    vy = 0f,
                                    width = 62f,
                                    height = 150f,
                                    telegraphTime = 0.72f,
                                    maxAge = 1.38f
                                )
                            )
                        }
                        boss.attackTimer = 1.65f
                    }
                    3 -> {
                        // Triple chili wave!
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.CHILE_WAVE,
                                    x = boss.x - 40f + i * 105f,
                                    y = GROUND_Y - 95f - (i % 2) * 52f,
                                    vx = -410f,
                                    vy = 0f,
                                    width = 58f,
                                    height = 32f
                                )
                            )
                        }
                        boss.attackTimer = 1.45f
                    }
                    else -> {
                        // Spatula boomerang + low taco combo!
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SPATULA_BOOMERANG,
                                x = boss.x - 70f,
                                y = GROUND_Y - 125f,
                                vx = -540f,
                                vy = 0f,
                                width = 82f,
                                height = 42f,
                                rotSpeed = 520f,
                                maxAge = 4.2f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TACO_DORADO,
                                x = boss.apprenticeX - 30f,
                                y = GROUND_Y - 46f,
                                vx = -450f,
                                vy = 0f,
                                width = 70f,
                                height = 38f
                            )
                        )
                        boss.attackTimer = 1.5f
                    }
                }
                else -> when (step % 5) {
                    // Phase 3: ¡COMAL ARDIENDO! Fast dramatic combos
                    0 -> {
                        // Fast Trompo + high pink radish to parry over it!
                        boss.telegraphTimer = 0.5f
                        boss.telegraphLabel = "¡TROMPO FURIOSO!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TROMPO_DASH,
                                x = boss.x - 60f,
                                y = GROUND_Y - 62f,
                                vx = -615f,
                                vy = 0f,
                                width = 82f,
                                height = 104f,
                                telegraphTime = 0.45f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.RADISH_PINK,
                                x = boss.x - 10f,
                                y = GROUND_Y - 190f,
                                vx = -350f,
                                vy = -60f,
                                width = 48f,
                                height = 48f,
                                parryable = true,
                                rotSpeed = 300f,
                                bouncesLeft = 2
                            )
                        )
                        audio.playBonk()
                        boss.attackTimer = 1.45f
                    }
                    1 -> {
                        // Dense fan of 4 salsa drops
                        repeat(4) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = if (i % 2 == 0) HazardKind.SALSA_DROP_RED else HazardKind.SALSA_DROP_GREEN,
                                    x = boss.x - 50f,
                                    y = boss.y - 135f,
                                    vx = -260f - i * 115f,
                                    vy = -480f - (i % 2) * 55f,
                                    width = 32f,
                                    height = 36f
                                )
                            )
                        }
                        boss.attackTimer = 1.3f
                    }
                    2 -> {
                        // Triple staggered tacos dorados + lime parry
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.TACO_DORADO,
                                    x = boss.apprenticeX - i * 95f,
                                    y = GROUND_Y - 46f - (i % 2) * 95f,
                                    vx = -490f,
                                    vy = 0f,
                                    width = 70f,
                                    height = 38f
                                )
                            )
                        }
                        boss.attackTimer = 1.45f
                    }
                    3 -> {
                        // Double boomerang spatulas!
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SPATULA_BOOMERANG,
                                x = boss.x - 70f,
                                y = GROUND_Y - 122f,
                                vx = -590f,
                                vy = 0f,
                                width = 82f,
                                height = 42f,
                                rotSpeed = 560f,
                                maxAge = 4.0f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.LIME_PINK,
                                x = boss.x - 40f,
                                y = GROUND_Y - 140f,
                                vx = -335f,
                                vy = -200f,
                                width = 46f,
                                height = 46f,
                                parryable = true,
                                rotSpeed = 260f,
                                bouncesLeft = 3
                            )
                        )
                        boss.attackTimer = 1.4f
                    }
                    else -> {
                        // Volcano flames + chili wave
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.VOLCANO_FLAME,
                                    x = 160f + i * 255f + Random.nextFloat() * 65f,
                                    y = GROUND_Y - 75f,
                                    vx = 0f,
                                    vy = 0f,
                                    width = 62f,
                                    height = 150f,
                                    telegraphTime = 0.65f,
                                    maxAge = 1.32f
                                )
                            )
                        }
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.CHILE_WAVE,
                                x = boss.x - 40f,
                                y = GROUND_Y - 135f,
                                vx = -450f,
                                vy = 0f,
                                width = 58f,
                                height = 32f
                            )
                        )
                        boss.attackTimer = 1.45f
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 2: "Por no lavar los trastes" (Mamá con un tope)
    // -------------------------------------------------------------------------
    private fun updateMamaTopeBoss(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.68f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.phaseBurstTimer = 0.85f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡A LAVAR TODO!"
            screenShake = 18f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 110f, count = 22, colorArgb = 0xFF7EC8D9)
            addFloatingText("¡FASE 2!", boss.x - 45f, boss.y - 220f, 0xFFC8322D)
        } else if (boss.phaseNumber == 2 && ratio <= 0.35f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡TOPE SUPREMO!"
            screenShake = 22f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 110f, count = 26, colorArgb = 0xFFF25C9D)
            addFloatingText("¡FASE FINAL!", boss.x - 65f, boss.y - 228f, 0xFFF7C948)
        }

        val speedMul = when (boss.phaseNumber) {
            3 -> 3.1f
            2 -> 2.5f
            else -> 1.8f
        }
        boss.x = boss.baseX + sin(boss.animTime * speedMul) * 42f
        boss.y = GROUND_Y - abs(sin(boss.animTime * (speedMul * 0.9f))) * 22f

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            when (boss.phaseNumber) {
                1 -> when (step % 5) {
                    0 -> {
                        // Boomerang giant Tupperware (Tope!)
                        boss.telegraphTimer = 0.45f
                        boss.telegraphLabel = "¡TOPE!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TOPE_BOOMERANG,
                                x = boss.x - 75f,
                                y = GROUND_Y - 125f,
                                vx = -540f,
                                vy = 0f,
                                width = 88f,
                                height = 66f,
                                rotSpeed = 300f,
                                maxAge = 4.6f
                            )
                        )
                        audio.playBonk()
                        boss.attackTimer = 1.75f
                    }
                    1 -> {
                        // Sliding soapy porcelain plates
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.PLATE_SLIDE,
                                    x = boss.x - 50f + i * 160f,
                                    y = GROUND_Y - 26f,
                                    vx = -410f,
                                    vy = 0f,
                                    width = 68f,
                                    height = 30f
                                )
                            )
                        }
                        boss.attackTimer = 1.5f
                    }
                    2 -> {
                        // NEW: Tumbling flying mugs!
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.FLYING_CUP,
                                    x = boss.x - 50f,
                                    y = boss.y - 140f,
                                    vx = -310f - i * 120f,
                                    vy = -420f - i * 45f,
                                    width = 48f,
                                    height = 48f,
                                    rotSpeed = 320f
                                )
                            )
                        }
                        boss.attackTimer = 1.5f
                    }
                    3 -> {
                        // Parryable pink soap bubbles!
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.SOAP_BUBBLE_PINK,
                                    x = boss.x - 45f + i * 120f,
                                    y = GROUND_Y - 145f - i * 45f,
                                    vx = -235f,
                                    vy = 0f,
                                    width = 52f,
                                    height = 52f,
                                    parryable = true
                                )
                            )
                        }
                        boss.attackTimer = 1.4f
                    }
                    else -> {
                        // High boomerang Tope (duck under!)
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TOPE_BOOMERANG,
                                x = boss.x - 70f,
                                y = GROUND_Y - 102f,
                                vx = -520f,
                                vy = 0f,
                                width = 84f,
                                height = 62f,
                                rotSpeed = -320f,
                                maxAge = 4.2f
                            )
                        )
                        boss.attackTimer = 1.6f
                    }
                }
                2 -> when (step % 5) {
                    0 -> {
                        // Falling Tupperware lids with shadows
                        repeat(3) { i ->
                            val lx = 180f + i * 240f + Random.nextFloat() * 100f
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.TOPE_LID_FALL,
                                    x = lx,
                                    y = -60f - i * 70f,
                                    vx = 0f,
                                    vy = 470f,
                                    width = 88f,
                                    height = 30f,
                                    telegraphTime = 0.52f
                                )
                            )
                        }
                        boss.attackTimer = 1.65f
                    }
                    1 -> {
                        // Bouncing angry dish sponges
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SPONGE_BOUNCE,
                                x = boss.x - 60f,
                                y = GROUND_Y - 150f,
                                vx = -355f,
                                vy = -380f,
                                width = 62f,
                                height = 44f,
                                rotSpeed = 200f,
                                bouncesLeft = 5
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SOAP_BUBBLE_PINK,
                                x = boss.x - 30f,
                                y = GROUND_Y - 180f,
                                vx = -255f,
                                vy = 0f,
                                width = 52f,
                                height = 52f,
                                parryable = true
                            )
                        )
                        boss.attackTimer = 1.4f
                    }
                    2 -> {
                        // NEW: Foamy Soap Jet wave!
                        boss.telegraphTimer = 0.5f
                        boss.telegraphLabel = "¡ESPUMA!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SOAP_JET,
                                x = boss.x - 85f,
                                y = GROUND_Y - 82f,
                                vx = -435f,
                                vy = 0f,
                                width = 52f,
                                height = 162f,
                                telegraphTime = 0.35f
                            )
                        )
                        boss.attackTimer = 1.55f
                    }
                    3 -> {
                        // Mega Tope slam foam shockwave!
                        boss.telegraphTimer = 0.55f
                        boss.telegraphLabel = "¡TOPAZO!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SHOCKWAVE_FOAM,
                                x = boss.x - 95f,
                                y = GROUND_Y - 38f,
                                vx = -490f,
                                vy = 0f,
                                width = 70f,
                                height = 74f,
                                telegraphTime = 0.35f
                            )
                        )
                        screenShake = 11f
                        audio.playBonk()
                        boss.attackTimer = 1.5f
                    }
                    else -> {
                        // Triple porcelain plate rush + flying cup!
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.PLATE_SLIDE,
                                    x = boss.x - 45f + i * 145f,
                                    y = GROUND_Y - 26f,
                                    vx = -470f,
                                    vy = 0f,
                                    width = 68f,
                                    height = 30f
                                )
                            )
                        }
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.FLYING_CUP,
                                x = boss.x - 50f,
                                y = boss.y - 150f,
                                vx = -360f,
                                vy = -440f,
                                width = 48f,
                                height = 48f,
                                rotSpeed = 380f
                            )
                        )
                        boss.attackTimer = 1.55f
                    }
                }
                else -> when (step % 5) {
                    // Phase 3: ¡NO SALES HASTA QUE BRILLE!
                    0 -> {
                        // Double boomerang Tope + pink bubble!
                        boss.telegraphTimer = 0.45f
                        boss.telegraphLabel = "¡DOBLE TOPE!"
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TOPE_BOOMERANG,
                                x = boss.x - 70f,
                                y = GROUND_Y - 122f,
                                vx = -615f,
                                vy = 0f,
                                width = 88f,
                                height = 66f,
                                rotSpeed = 390f,
                                maxAge = 4.2f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SOAP_BUBBLE_PINK,
                                x = boss.x - 20f,
                                y = GROUND_Y - 175f,
                                vx = -275f,
                                vy = 0f,
                                width = 52f,
                                height = 52f,
                                parryable = true
                            )
                        )
                        audio.playBonk()
                        boss.attackTimer = 1.4f
                    }
                    1 -> {
                        // Twin bouncing sponges!
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.SPONGE_BOUNCE,
                                    x = boss.x - 55f - i * 80f,
                                    y = GROUND_Y - 150f - i * 40f,
                                    vx = -390f - i * 50f,
                                    vy = -380f - i * 70f,
                                    width = 62f,
                                    height = 44f,
                                    rotSpeed = 240f,
                                    bouncesLeft = 5
                                )
                            )
                        }
                        boss.attackTimer = 1.45f
                    }
                    2 -> {
                        // Falling lids storm!
                        repeat(4) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.TOPE_LID_FALL,
                                    x = 140f + i * 195f + Random.nextFloat() * 55f,
                                    y = -60f - i * 55f,
                                    vx = 0f,
                                    vy = 520f,
                                    width = 88f,
                                    height = 30f,
                                    telegraphTime = 0.45f
                                )
                            )
                        }
                        boss.attackTimer = 1.45f
                    }
                    3 -> {
                        // Soap jet + shockwave foam!
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SOAP_JET,
                                x = boss.x - 80f,
                                y = GROUND_Y - 82f,
                                vx = -490f,
                                vy = 0f,
                                width = 52f,
                                height = 162f,
                                telegraphTime = 0.3f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SOAP_BUBBLE_PINK,
                                x = boss.x - 20f,
                                y = GROUND_Y - 185f,
                                vx = -260f,
                                vy = 0f,
                                width = 52f,
                                height = 52f,
                                parryable = true
                            )
                        )
                        boss.attackTimer = 1.45f
                    }
                    else -> {
                        // Triple flying mugs + fast sliding plate
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.FLYING_CUP,
                                    x = boss.x - 45f,
                                    y = boss.y - 140f,
                                    vx = -290f - i * 115f,
                                    vy = -450f - (i % 2) * 50f,
                                    width = 48f,
                                    height = 48f,
                                    rotSpeed = 400f
                                )
                            )
                        }
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.PLATE_SLIDE,
                                x = boss.x - 50f,
                                y = GROUND_Y - 26f,
                                vx = -510f,
                                vy = 0f,
                                width = 68f,
                                height = 30f
                            )
                        )
                        boss.attackTimer = 1.4f
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 3: "Chatalixis" (Escape from Brown Boxer Dog with White Patches)
    // -------------------------------------------------------------------------
    private fun updateChatalixisChase(dt: Float) {
        chaseProgress = (elapsedSec / chaseDuration).coerceIn(0f, 1f)
        if (boss.phaseNumber == 1 && chaseProgress >= 0.35f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.telegraphTimer = 1.1f
            boss.telegraphLabel = "¡CORRE MÁS RÁPIDO!"
            audio.playBark()
            screenShake = 12f
        } else if (boss.phaseNumber == 2 && chaseProgress >= 0.70f) {
            boss.phaseNumber = 3
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡RECTA FINAL!"
            audio.playBark()
            screenShake = 14f
        }

        val runSpeed = 415f + chaseProgress * 145f
        scrollOffset += runSpeed * dt

        // Boxer dog chases & lunges on the left side!
        if (boss.dogStunTimer > 0f) {
            boss.dogStunTimer = max(0f, boss.dogStunTimer - dt)
            boss.dogChaseX = max(92f, boss.dogChaseX - dt * 125f)
            boss.dogMouthOpen = 0.2f
            boss.dogLunging = false
        } else if (boss.dogLungeTimer > 0f) {
            boss.dogLungeTimer = max(0f, boss.dogLungeTimer - dt)
            boss.dogChaseX = (boss.dogChaseX + dt * 210f).coerceAtMost(380f)
            boss.dogMouthOpen = 1f
            boss.dogLunging = true
        } else {
            boss.dogLunging = false
            val targetX = 165f + chaseProgress * 130f
            boss.dogChaseX += (targetX - boss.dogChaseX) * dt * 0.58f + sin(boss.animTime * 4.5f) * 18f * dt
            boss.dogChaseX = boss.dogChaseX.coerceIn(92f, 355f)
            boss.dogMouthOpen = 0.55f + 0.45f * abs(sin(boss.animTime * 6f))
        }

        if (chaseProgress >= 1f) {
            triggerVictory()
            return
        }

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            val cadence = when (boss.phaseNumber) {
                3 -> 1.12f
                2 -> 1.25f
                else -> 1.40f
            }
            when (step % 8) {
                0 -> {
                    // Ground crate to jump over
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CRATE_OBSTACLE,
                            x = WORLD_W + 80f,
                            y = GROUND_Y - 38f,
                            vx = -runSpeed,
                            vy = 0f,
                            width = 74f,
                            height = 76f
                        )
                    )
                    boss.attackTimer = cadence
                }
                1 -> {
                    // Overhead clothesline to duck under!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CLOTHESLINE_LOW,
                            x = WORLD_W + 100f,
                            y = GROUND_Y - 122f,
                            vx = -runSpeed,
                            vy = 0f,
                            width = 112f,
                            height = 74f
                        )
                    )
                    boss.attackTimer = cadence
                }
                2 -> {
                    // Chatalixis sonic BARK ring (double in phase 3!)
                    boss.telegraphTimer = 0.4f
                    boss.telegraphLabel = "¡GUAU!"
                    audio.playBark()
                    screenShake = 8f
                    val count = if (boss.phaseNumber >= 3) 2 else 1
                    repeat(count) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.BARK_RING,
                                x = boss.dogChaseX + 110f - i * 165f,
                                y = GROUND_Y - 58f,
                                vx = 490f + boss.phaseNumber * 20f,
                                vy = 0f,
                                width = 48f,
                                height = 84f
                            )
                        )
                    }
                    boss.attackTimer = cadence + 0.1f
                }
                3 -> {
                    // NEW: Drooling globs hurled by Chatalixis!
                    boss.telegraphTimer = 0.35f
                    boss.telegraphLabel = "¡BABA!"
                    repeat(2) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.DROOL_GLOB,
                                x = boss.dogChaseX + 110f,
                                y = GROUND_Y - 140f,
                                vx = 300f + i * 130f,
                                vy = -410f - i * 40f,
                                width = 36f,
                                height = 28f
                            )
                        )
                    }
                    boss.attackTimer = cadence
                }
                4 -> {
                    // Parryable pink bone / ball!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = if (step % 2 == 0) HazardKind.BONE_PINK else HazardKind.BALL_PINK,
                            x = WORLD_W + 90f,
                            y = GROUND_Y - 150f,
                            vx = -runSpeed * 0.9f,
                            vy = 0f,
                            width = 54f,
                            height = 50f,
                            parryable = true,
                            rotSpeed = 240f
                        )
                    )
                    boss.attackTimer = cadence - 0.1f
                }
                5 -> {
                    // NEW: Boxer lunge + chewed bouncing slipper!
                    boss.telegraphTimer = 0.5f
                    boss.telegraphLabel = "¡TE AGARRO!"
                    boss.dogLungeTimer = 0.45f
                    audio.playBark()
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CHEWED_SLIPPER,
                            x = WORLD_W + 90f,
                            y = GROUND_Y - 120f,
                            vx = -runSpeed * 0.85f,
                            vy = -340f,
                            width = 56f,
                            height = 28f,
                            rotSpeed = 280f,
                            bouncesLeft = 4
                        )
                    )
                    boss.attackTimer = cadence + 0.1f
                }
                6 -> {
                    // Combo: crate + pink bone floating above it!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CRATE_OBSTACLE,
                            x = WORLD_W + 80f,
                            y = GROUND_Y - 38f,
                            vx = -runSpeed,
                            vy = 0f,
                            width = 74f,
                            height = 76f
                        )
                    )
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.BONE_PINK,
                            x = WORLD_W + 80f,
                            y = GROUND_Y - 165f,
                            vx = -runSpeed,
                            vy = 0f,
                            width = 54f,
                            height = 50f,
                            parryable = true,
                            rotSpeed = 220f
                        )
                    )
                    boss.attackTimer = cadence + 0.05f
                }
                else -> {
                    // Flowerpot hop!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.FLOWERPOT,
                            x = WORLD_W + 80f,
                            y = GROUND_Y - 34f,
                            vx = -runSpeed * 1.05f,
                            vy = 0f,
                            width = 58f,
                            height = 68f
                        )
                    )
                    boss.attackTimer = cadence - 0.15f
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 4 (NEW): "¡Cuidado con las chispas!" (Niños de la Pirotecnia)
    // -------------------------------------------------------------------------
    private fun updatePirotecniaBoss(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.68f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.phaseBurstTimer = 0.85f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡MÁS CHISPAS!"
            screenShake = 16f
            audio.playFireworkPop()
            spawnDustBurst(boss.x, boss.y - 110f, count = 22, colorArgb = 0xFFFFD166)
            addFloatingText("¡FASE 2!", boss.x - 45f, boss.y - 210f, 0xFFFF4D94)
        } else if (boss.phaseNumber == 2 && ratio <= 0.35f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡GRAN FINAL!"
            screenShake = 20f
            audio.playFireworkPop()
            spawnDustBurst(boss.x, boss.y - 110f, count = 26, colorArgb = 0xFF4BD1B4)
            addFloatingText("¡FASE FINAL!", boss.x - 65f, boss.y - 220f, 0xFFFFE066)
        }

        val speedMul = when (boss.phaseNumber) {
            3 -> 3.0f
            2 -> 2.3f
            else -> 1.6f
        }
        boss.x = boss.baseX + sin(boss.animTime * speedMul) * 36f
        boss.y = GROUND_Y

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            val cadence = when (boss.phaseNumber) {
                3 -> 1.28f
                2 -> 1.42f
                else -> 1.56f
            }
            when (step % 6) {
                0 -> {
                    // Tossed glowing sparkler arcs (can dodge OR block with ESC!)
                    val count = if (boss.phaseNumber >= 2) 3 else 2
                    repeat(count) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SPARK_ARC,
                                x = boss.x - 50f,
                                y = GROUND_Y - 135f,
                                vx = -290f - i * 115f,
                                vy = -440f - i * 45f,
                                width = 44f,
                                height = 44f,
                                rotSpeed = 280f
                            )
                        )
                    }
                    audio.playFireworkPop()
                    boss.attackTimer = cadence
                }
                1 -> {
                    // Spinning ground rehilete/buscapiés rolling across the stones!
                    boss.telegraphTimer = 0.45f
                    boss.telegraphLabel = "¡REHILETE!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.PINWHEEL_ROLL,
                            x = boss.x - 70f,
                            y = GROUND_Y - 34f,
                            vx = -440f - boss.phaseNumber * 40f,
                            vy = 0f,
                            width = 56f,
                            height = 56f,
                            rotSpeed = 520f
                        )
                    )
                    boss.attackTimer = cadence
                }
                2 -> {
                    // Parryable pink glowing star firework!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.FIREWORK_PINK,
                            x = boss.x - 45f,
                            y = GROUND_Y - 160f,
                            vx = -295f,
                            vy = 0f,
                            width = 52f,
                            height = 52f,
                            parryable = true,
                            rotSpeed = 220f
                        )
                    )
                    boss.attackTimer = cadence - 0.1f
                }
                3 -> {
                    // Diagonal whistling rocket volley!
                    boss.telegraphTimer = 0.5f
                    boss.telegraphLabel = "¡COHETITOS!"
                    val count = if (boss.phaseNumber >= 3) 3 else 2
                    repeat(count) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.ROCKET_VOLLEY,
                                x = boss.x - 50f + i * 110f,
                                y = GROUND_Y - 95f - (i % 2) * 58f,
                                vx = -510f,
                                vy = 0f,
                                width = 62f,
                                height = 28f
                            )
                        )
                    }
                    audio.playFireworkPop()
                    boss.attackTimer = cadence
                }
                4 -> {
                    // Ground sparkling fountain burst with floor telegraph!
                    val fountains = if (boss.phaseNumber >= 2) 3 else 2
                    repeat(fountains) { i ->
                        val fx = 180f + i * 240f + Random.nextFloat() * 80f
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.FOUNTAIN_BURST,
                                x = fx,
                                y = GROUND_Y - 75f,
                                vx = 0f,
                                vy = 0f,
                                width = 60f,
                                height = 148f,
                                telegraphTime = 0.68f,
                                maxAge = 1.35f
                            )
                        )
                    }
                    boss.attackTimer = cadence + 0.1f
                }
                else -> {
                    // Confetti cracker rain dropping from sky!
                    repeat(3) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.CRACKER_RAIN,
                                x = 160f + i * 230f + Random.nextFloat() * 85f,
                                y = -60f - i * 50f,
                                vx = 0f,
                                vy = 450f,
                                width = 44f,
                                height = 52f,
                                telegraphTime = 0.48f
                            )
                        )
                    }
                    boss.attackTimer = cadence
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 5 (NEW): "¡Por la Coca-Cola!" (Casa -> La Tiendita -> Casa)
    // -------------------------------------------------------------------------
    // -------------------------------------------------------------------------
    // LEVEL 6: "¡Pirotecnia contra hormigas!" (Reina Hormiga Gigante)
    // -------------------------------------------------------------------------
    private fun updateHormigasBoss(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.68f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.phaseBurstTimer = 0.85f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡COLONIA FURIOSA!"
            screenShake = 18f
            audio.playFireworkPop()
            spawnDustBurst(boss.x, boss.y - 120f, count = 24, colorArgb = 0xFFF59E0B)
            addFloatingText("¡FASE 2!", boss.x - 45f, boss.y - 245f, 0xFFFFB703)
        } else if (boss.phaseNumber == 2 && ratio <= 0.34f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡REINA SUPREMA!"
            screenShake = 22f
            audio.playFireworkPop()
            spawnDustBurst(boss.x, boss.y - 120f, count = 28, colorArgb = 0xFFFF4D94)
            addFloatingText("¡FASE FINAL!", boss.x - 65f, boss.y - 255f, 0xFFF7C948)
        }

        val swaySpeed = when (boss.phaseNumber) {
            3 -> 3.0f
            2 -> 2.3f
            else -> 1.5f
        }
        boss.x = boss.baseX + sin(boss.animTime * swaySpeed) * 44f
        boss.y = GROUND_Y

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            when (boss.phaseNumber) {
                1 -> when (step % 4) {
                    0 -> {
                        // Marching giant soldier ants emerging from the anthill!
                        boss.telegraphTimer = 0.4f
                        boss.telegraphLabel = "¡HORMIGAS!"
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_MARCHER,
                                    x = boss.x - 60f + i * 95f,
                                    y = GROUND_Y - 26f,
                                    vx = -315f - i * 25f,
                                    vy = 0f,
                                    width = 62f,
                                    height = 46f
                                )
                            )
                        }
                        boss.attackTimer = 1.65f
                    }
                    1 -> {
                        // Acid arc droplets from the queen
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_ACID_DROP,
                                    x = boss.x - 75f,
                                    y = GROUND_Y - 145f,
                                    vx = -290f - i * 115f,
                                    vy = -490f - i * 45f,
                                    width = 40f,
                                    height = 34f
                                )
                            )
                        }
                        boss.attackTimer = 1.5f
                    }
                    2 -> {
                        // Pink parryable sugar cube tossed out of the mound!
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SUGAR_CUBE_PINK,
                                x = boss.x - 65f,
                                y = GROUND_Y - 135f,
                                vx = -330f,
                                vy = -40f,
                                width = 48f,
                                height = 48f,
                                parryable = true,
                                rotSpeed = 160f
                            )
                        )
                        boss.attackTimer = 1.25f
                    }
                    else -> {
                        // Low rolling anthill dirt wave
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.ANT_DIRT_WAVE,
                                x = boss.x - 50f,
                                y = GROUND_Y - 24f,
                                vx = -390f,
                                vy = 0f,
                                width = 72f,
                                height = 48f
                            )
                        )
                        boss.attackTimer = 1.35f
                    }
                }
                2 -> when (step % 4) {
                    0 -> {
                        // Leaping giant ant ambush with shadow telegraph!
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_LEAP,
                                    x = (player.x + (i * 195f - 50f)).coerceIn(130f, 820f),
                                    y = -40f,
                                    vx = 0f,
                                    vy = 540f,
                                    width = 58f,
                                    height = 48f,
                                    telegraphTime = 0.65f + i * 0.14f,
                                    maxAge = 3.2f
                                )
                            )
                        }
                        boss.attackTimer = 1.55f
                    }
                    1 -> {
                        // Marcher + parryable pink sugar cube combo
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.ANT_MARCHER,
                                x = boss.x - 55f,
                                y = GROUND_Y - 26f,
                                vx = -375f,
                                vy = 0f,
                                width = 62f,
                                height = 46f
                            )
                        )
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SUGAR_CUBE_PINK,
                                x = boss.x - 70f,
                                y = GROUND_Y - 148f,
                                vx = -360f,
                                vy = 0f,
                                width = 48f,
                                height = 48f,
                                parryable = true,
                                rotSpeed = 200f
                            )
                        )
                        boss.attackTimer = 1.35f
                    }
                    2 -> {
                        // Acid rain volley!
                        repeat(4) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_ACID_DROP,
                                    x = boss.x - 70f,
                                    y = GROUND_Y - 155f,
                                    vx = -255f - i * 110f,
                                    vy = -520f - (i % 2) * 80f,
                                    width = 40f,
                                    height = 34f
                                )
                            )
                        }
                        boss.attackTimer = 1.45f
                    }
                    else -> {
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.ANT_DIRT_WAVE,
                                x = boss.x - 50f,
                                y = GROUND_Y - 24f,
                                vx = -450f,
                                vy = 0f,
                                width = 74f,
                                height = 50f
                            )
                        )
                        boss.attackTimer = 1.15f
                    }
                }
                else -> when (step % 3) {
                    0 -> {
                        // Rapid giant ant march + sky leap ambush!
                        repeat(2) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_MARCHER,
                                    x = boss.x - 45f + i * 90f,
                                    y = GROUND_Y - 26f,
                                    vx = -410f - i * 40f,
                                    vy = 0f,
                                    width = 62f,
                                    height = 46f
                                )
                            )
                        }
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.SUGAR_CUBE_PINK,
                                x = boss.x - 65f,
                                y = GROUND_Y - 150f,
                                vx = -390f,
                                vy = 0f,
                                width = 48f,
                                height = 48f,
                                parryable = true,
                                rotSpeed = 240f
                            )
                        )
                        boss.attackTimer = 1.25f
                    }
                    1 -> {
                        repeat(3) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_LEAP,
                                    x = (170f + i * 245f + Random.nextFloat() * 40f),
                                    y = -40f,
                                    vx = 0f,
                                    vy = 600f,
                                    width = 58f,
                                    height = 48f,
                                    telegraphTime = 0.58f + i * 0.1f,
                                    maxAge = 3.0f
                                )
                            )
                        }
                        boss.attackTimer = 1.35f
                    }
                    else -> {
                        repeat(4) { i ->
                            hazards.add(
                                Hazard(
                                    id = nextId++,
                                    kind = HazardKind.ANT_ACID_DROP,
                                    x = boss.x - 75f,
                                    y = GROUND_Y - 160f,
                                    vx = -260f - i * 120f,
                                    vy = -560f,
                                    width = 40f,
                                    height = 34f
                                )
                            )
                        }
                        boss.attackTimer = 1.25f
                    }
                }
            }
        }
    }

    private fun updateTienditaMission(dt: Float) {
        val rawProgress = (elapsedSec / tienditaDuration).coerceIn(0f, 1f)

        // Trigger hilarious mid-level store purchase cinematic at 48%!
        if (boss.errandStage == ErrandStage.OUTBOUND && rawProgress >= 0.48f) {
            boss.errandStage = ErrandStage.BUYING
            boss.hasCocaCola = true
            boss.storeCinematicProgress = 0f
            storeCinematicTimer = 0f
            chaseProgress = 0.50f
            hazards.clear()
            bullets.clear()
            phase = GamePhase.STORE_CINEMATIC
            audio.playCoinJingle()
            audio.playSodaFizz()
            spawnDustBurst(player.x, player.y - 60f, count = 20, colorArgb = 0xFFFFD166)
            return
        }

        chaseProgress = if (boss.errandStage == ErrandStage.OUTBOUND) {
            rawProgress
        } else {
            (0.52f + ((rawProgress - 0.48f) / 0.52f) * 0.48f).coerceIn(0.52f, 1f)
        }

        if (boss.phaseNumber == 1 && chaseProgress >= 0.25f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.telegraphTimer = 1.1f
            boss.telegraphLabel = "¡ACELERAN LAS MOTOS!"
            audio.playMotoRev()
            screenShake = 10f
        }

        val runSpeed = if (boss.errandStage == ErrandStage.RETURN) 495f + chaseProgress * 115f else 425f + chaseProgress * 100f
        scrollOffset += runSpeed * dt

        // Motorcycle raiders chase closely behind on the left!
        if (boss.dogStunTimer > 0f) {
            boss.dogStunTimer = max(0f, boss.dogStunTimer - dt)
            boss.dogChaseX = max(95f, boss.dogChaseX - dt * 135f)
            boss.motoWheelie = max(0f, boss.motoWheelie - dt * 3f)
        } else if (boss.dogLungeTimer > 0f) {
            boss.dogLungeTimer = max(0f, boss.dogLungeTimer - dt)
            boss.dogChaseX = (boss.dogChaseX + dt * 210f).coerceAtMost(360f)
            boss.motoWheelie = 1f
        } else {
            val targetX = 175f + (if (boss.errandStage == ErrandStage.RETURN) 65f else 20f)
            boss.dogChaseX += (targetX - boss.dogChaseX) * dt * 0.65f + sin(boss.animTime * 4.8f) * 20f * dt
            boss.dogChaseX = boss.dogChaseX.coerceIn(95f, 340f)
            boss.motoWheelie = 0.2f + 0.15f * abs(sin(boss.animTime * 6f))
        }

        if (chaseProgress >= 1f) {
            triggerVictory()
            return
        }

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            val cadence = if (boss.errandStage == ErrandStage.RETURN) 1.08f else 1.32f
            when (step % 6) {
                0 -> {
                    // Bright orange road cone to jump over
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.TRAFFIC_CONE,
                            x = WORLD_W + 75f,
                            y = GROUND_Y - 32f,
                            vx = -runSpeed,
                            vy = 0f,
                            width = 52f,
                            height = 64f
                        )
                    )
                    boss.attackTimer = cadence
                }
                1 -> {
                    // High motorcycle exhaust cloud (duck under!)
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.EXHAUST_CLOUD,
                            x = WORLD_W + 90f,
                            y = GROUND_Y - 122f,
                            vx = -runSpeed * 1.06f,
                            vy = 0f,
                            width = 96f,
                            height = 64f
                        )
                    )
                    boss.attackTimer = cadence
                }
                2 -> {
                    // Biker throws spinning wrench trying to snatch your money / Coca-Cola!
                    boss.telegraphTimer = 0.4f
                    boss.telegraphLabel = if (boss.hasCocaCola) "¡SUELTA LA COCA!" else "¡SUELTA EL DINERO!"
                    audio.playMotoRev()
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.GRAB_WRENCH,
                            x = boss.dogChaseX + 95f,
                            y = GROUND_Y - 96f,
                            vx = 475f + (if (boss.hasCocaCola) 55f else 0f),
                            vy = 0f,
                            width = 56f,
                            height = 30f,
                            rotSpeed = 480f
                        )
                    )
                    boss.attackTimer = cadence
                }
                3 -> {
                    // Parryable pink soda bottle cap!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.SODA_CAP_PINK,
                            x = WORLD_W + 80f,
                            y = GROUND_Y - 155f,
                            vx = -runSpeed * 0.88f,
                            vy = 0f,
                            width = 48f,
                            height = 48f,
                            parryable = true,
                            rotSpeed = 260f
                        )
                    )
                    boss.attackTimer = cadence - 0.1f
                }
                4 -> {
                    // Rolling bouncing tire!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.ROLLING_TIRE,
                            x = WORLD_W + 90f,
                            y = GROUND_Y - 110f,
                            vx = -runSpeed * 0.92f,
                            vy = -310f,
                            width = 58f,
                            height = 58f,
                            rotSpeed = -420f,
                            bouncesLeft = 4
                        )
                    )
                    boss.attackTimer = cadence
                }
                else -> {
                    // Yellow street speed bump + biker wheelie lunge!
                    boss.dogLungeTimer = 0.48f
                    audio.playMotoRev()
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.SPEED_BUMP,
                            x = WORLD_W + 80f,
                            y = GROUND_Y - 18f,
                            vx = -runSpeed,
                            vy = 0f,
                            width = 84f,
                            height = 34f
                        )
                    )
                    boss.attackTimer = cadence
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 7: ABUELITA MALICE ("¡A barrer bien!") — Frantic broom chase!
    // -------------------------------------------------------------------------
    private fun updateAbuelitaMaliceChase(dt: Float) {
        scrollOffset += dt * 360f
        chaseProgress = (elapsedSec / maliceDuration).coerceIn(0f, 1f)
        if (chaseProgress >= 1f) {
            triggerVictory()
            return
        }

        if (boss.dogStunTimer > 0f) {
            boss.dogStunTimer = max(0f, boss.dogStunTimer - dt)
            boss.dogChaseX = max(92f, boss.dogChaseX - 24f * dt)
        } else {
            val targetX = 215f + chaseProgress * 125f + sin(boss.animTime * 2.2f) * 44f
            boss.dogChaseX += (targetX - boss.dogChaseX) * min(1f, dt * 3.0f)
        }

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            when (step % 5) {
                0 -> {
                    // Spinning flying chancla!
                    boss.telegraphTimer = 0.45f
                    boss.telegraphLabel = "¡CHANCLA VOLADORA!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CHANCLA_SPIN,
                            x = boss.dogChaseX + 60f,
                            y = GROUND_Y - 122f,
                            vx = 490f,
                            vy = -120f,
                            width = 58f,
                            height = 28f,
                            rotSpeed = 720f
                        )
                    )
                    audio.playBonk()
                    boss.attackTimer = 1.45f
                }
                1 -> {
                    // Spilled mop bucket obstacle coming from the right!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.MOP_BUCKET,
                            x = WORLD_W + 60f,
                            y = GROUND_Y - 26f,
                            vx = -410f,
                            vy = 0f,
                            width = 58f,
                            height = 52f
                        )
                    )
                    boss.attackTimer = 1.4f
                }
                2 -> {
                    // Dust bunny rolling across the patio tiles!
                    repeat(2) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.DUST_BUNNY,
                                x = WORLD_W + 60f + i * 165f,
                                y = GROUND_Y - 34f - i * 48f,
                                vx = -430f,
                                vy = 0f,
                                width = 54f,
                                height = 52f,
                                rotSpeed = -320f
                            )
                        )
                    }
                    boss.attackTimer = 1.55f
                }
                3 -> {
                    // Pink soap bar to PARRY and stun Abuelita Malice!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.SOAP_BAR_PINK,
                            x = boss.dogChaseX + 70f,
                            y = GROUND_Y - 148f,
                            vx = 310f,
                            vy = -80f,
                            width = 52f,
                            height = 34f,
                            parryable = true,
                            rotSpeed = 240f,
                            bouncesLeft = 2
                        )
                    )
                    boss.attackTimer = 1.4f
                }
                else -> {
                    // Swept broom gust along the floor!
                    boss.telegraphTimer = 0.4f
                    boss.telegraphLabel = "¡ESCOBAZO!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.BROOM_SWEEP,
                            x = boss.dogChaseX + 75f,
                            y = GROUND_Y - 46f,
                            vx = 530f,
                            vy = 0f,
                            width = 76f,
                            height = 46f,
                            rotSpeed = 520f
                        )
                    )
                    audio.playDash()
                    boss.attackTimer = 1.5f
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 8: CLUB NOCTURNO MAMITAS PUEBLA — Little-Nightmares-style 2D stealth!
    // Interconnected rooms, underground maintenance tunnel, ladders, crates,
    // catwalks, locked hatch puzzle & guards who ONLY throw bottles if they spot you!
    // -------------------------------------------------------------------------
    private fun updateClubInfiltration(
        dt: Float,
        input: InputState,
        jumpJustPressed: Boolean,
        dashJustPressed: Boolean
    ) {
        player.invulnTimer = max(0f, player.invulnTimer - dt)
        player.dashCooldown = max(0f, player.dashCooldown - dt)
        player.fireCooldown = max(0f, player.fireCooldown - dt)
        player.parryWindowTimer = max(0f, player.parryWindowTimer - dt)
        player.swapPuffTimer = max(0f, player.swapPuffTimer - dt)
        player.shieldFlashTimer = max(0f, player.shieldFlashTimer - dt)
        player.landSquashTimer = max(0f, player.landSquashTimer - dt)
        player.jumpStretchTimer = max(0f, player.jumpStretchTimer - dt)
        player.trailX2 += (player.trailX1 - player.trailX2) * min(1f, dt * 16f)
        player.trailY2 += (player.trailY1 - player.trailY2) * min(1f, dt * 16f)
        player.trailX1 += (player.x - player.trailX1) * min(1f, dt * 22f)
        player.trailY1 += (player.y - player.trailY1) * min(1f, dt * 22f)

        val turboShield = PowerUpKind.TURBO_SHIELD in activePowers
        if (player.shieldBreakTimer > 0f) {
            player.shieldBreakTimer = max(0f, player.shieldBreakTimer - dt)
            player.shieldActive = false
            player.shieldEnergy = min(100f, player.shieldEnergy + (if (turboShield) 32f else 20f) * dt)
        } else if (input.shieldHeld && player.shieldEnergy > 2f && player.dashTimer <= 0f) {
            player.shieldActive = true
            player.shieldEnergy = max(0f, player.shieldEnergy - (if (turboShield) 13f else 22f) * dt)
        } else {
            player.shieldActive = false
            player.shieldEnergy = min(100f, player.shieldEnergy + (if (turboShield) 54f else 34f) * dt)
        }

        club.stealthAlert = max(0f, club.stealthAlert - dt * 1.4f)
        if (club.hasTunnelLever) {
            club.hatchOpenProgress = min(1f, club.hatchOpenProgress + dt * 1.6f)
        }

        // Check if aligned with any vertical ladder / floor grate connecting upper rooms & tunnel!
        val activeLadder = club.ladders.firstOrNull { lad ->
            abs(club.worldX - (lad.x + lad.width * 0.5f)) < lad.width * 0.52f
        }
        val inTunnelZone = player.y > CLUB_MAIN_FLOOR_Y + 38f
        club.insideTunnel = inTunnelZone

        // Transition smoothly onto ladder to descend into tunnel OR climb up into room!
        if (activeLadder != null) {
            if (!inTunnelZone && input.duck && player.y >= CLUB_MAIN_FLOOR_Y - 12f) {
                club.onLadder = true
            } else if (inTunnelZone && (jumpJustPressed || input.jumpHeld)) {
                club.onLadder = true
            }
        } else {
            club.onLadder = false
        }

        // Horizontal walk / dash speed
        val prevY = player.y
        if (dashJustPressed && player.dashCooldown <= 0f && player.dashTimer <= 0f && !club.onLadder) {
            player.dashTimer = 0.16f
            player.dashCooldown = 0.55f
            player.invulnTimer = max(player.invulnTimer, 0.2f)
            player.dashDir = if (abs(input.moveX) > 0.1f) (if (input.moveX > 0f) 1f else -1f) else player.facing
            audio.playDash()
            spawnDustBurst(player.x, player.y - 32f, count = 8, colorArgb = 0xFF67E8F9)
        }

        var nextWorldX = club.worldX
        if (club.onLadder && activeLadder != null) {
            player.ducking = false
            val ladCenter = activeLadder.x + activeLadder.width * 0.5f
            nextWorldX += (ladCenter - nextWorldX) * min(1f, dt * 12f)
            val climbSpeed = 245f
            when {
                input.duck -> {
                    player.y += climbSpeed * dt
                    if (player.y >= CLUB_TUNNEL_FLOOR_Y) {
                        player.y = CLUB_TUNNEL_FLOOR_Y
                        club.onLadder = false
                        player.onGround = true
                        player.vy = 0f
                        spawnDustBurst(player.x, player.y - 8f, count = 5, colorArgb = 0xFF94A3B8)
                    }
                }
                input.jumpHeld || jumpJustPressed -> {
                    player.y -= climbSpeed * dt
                    if (player.y <= CLUB_MAIN_FLOOR_Y) {
                        player.y = CLUB_MAIN_FLOOR_Y
                        club.onLadder = false
                        player.onGround = true
                        player.vy = 0f
                        spawnDustBurst(player.x, player.y - 8f, count = 5, colorArgb = 0xFF67E8F9)
                    }
                }
                else -> {
                    // Gently allow stepping off when near floor or bottom
                    if (abs(input.moveX) > 0.35f) {
                        if (abs(player.y - CLUB_MAIN_FLOOR_Y) < 28f) {
                            player.y = CLUB_MAIN_FLOOR_Y
                            club.onLadder = false
                        } else if (abs(player.y - CLUB_TUNNEL_FLOOR_Y) < 28f) {
                            player.y = CLUB_TUNNEL_FLOOR_Y
                            club.onLadder = false
                        }
                    }
                }
            }
            player.vx = 0f
            player.vy = 0f
        } else {
            val walkSpeed = if (inTunnelZone) 320f else 365f
            player.ducking = input.duck && (player.onGround || inTunnelZone)
            val moveVx = if (player.dashTimer > 0f) {
                player.dashTimer = max(0f, player.dashTimer - dt)
                player.dashDir * 680f
            } else {
                val factor = if (player.ducking) 0.52f else 1f
                input.moveX * walkSpeed * factor
            }
            player.vx = moveVx
            nextWorldX += moveVx * dt
            if (abs(input.moveX) > 0.1f) {
                player.facing = if (input.moveX >= 0f) 1f else -1f
            }

            // Coyote time + variable jump (in rooms you jump freely onto crates/catwalks; in tunnel low hop!)
            if (player.onGround) player.coyoteTimer = 0.12f else player.coyoteTimer = max(0f, player.coyoteTimer - dt)
            if (jumpJustPressed) player.jumpBufferTimer = 0.13f else player.jumpBufferTimer = max(0f, player.jumpBufferTimer - dt)

            if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
                player.vy = if (inTunnelZone) -430f else -710f
                player.onGround = false
                player.coyoteTimer = 0f
                player.jumpBufferTimer = 0f
                player.ducking = false
                player.jumpStretchTimer = 0.2f
                audio.playJump()
                spawnDustBurst(player.x, player.y - 6f, count = 5, colorArgb = 0xFF94A3B8)
            }
            if (!input.jumpHeld && player.vy < -240f) {
                player.vy *= 0.85f
            }
            player.vy += 1880f * dt
            player.y += player.vy * dt

            // Ground / Crate / Elevated Platform / Tunnel Floor collisions
            var landed = false
            if (inTunnelZone) {
                // Keep player under tunnel ceiling slab unless climbing ladder
                val tunnelCeiling = CLUB_SLAB_BOTTOM_Y + 56f
                if (player.y < tunnelCeiling) {
                    player.y = tunnelCeiling
                    if (player.vy < 0f) player.vy = 0f
                }
                if (player.y >= CLUB_TUNNEL_FLOOR_Y) {
                    if (!player.onGround && player.vy > 200f) player.landSquashTimer = 0.15f
                    player.y = CLUB_TUNNEL_FLOOR_Y
                    player.vy = 0f
                    landed = true
                }
            } else {
                // One-way landing on elevated catwalks & pipes!
                if (player.vy >= 0f) {
                    for (plat in club.platforms) {
                        if (nextWorldX in (plat.x - 16f)..(plat.x + plat.width + 16f) &&
                            prevY <= plat.topY + 14f && player.y >= plat.topY
                        ) {
                            if (!player.onGround && player.vy > 200f) player.landSquashTimer = 0.16f
                            player.y = plat.topY
                            player.vy = 0f
                            landed = true
                            break
                        }
                    }
                    // One-way landing on top of wooden crates!
                    if (!landed) {
                        for (crate in club.crates) {
                            val crateTop = CLUB_MAIN_FLOOR_Y - crate.height
                            if (nextWorldX in (crate.x - 12f)..(crate.x + crate.width + 12f) &&
                                prevY <= crateTop + 16f && player.y >= crateTop
                            ) {
                                if (!player.onGround && player.vy > 200f) player.landSquashTimer = 0.16f
                                player.y = crateTop
                                player.vy = 0f
                                landed = true
                                break
                            }
                        }
                    }
                }
                // Main floor snap (unless standing on open grate and holding duck)
                if (!landed && player.y >= CLUB_MAIN_FLOOR_Y) {
                    if (!player.onGround && player.vy > 200f) {
                        player.landSquashTimer = 0.16f
                        spawnDustBurst(player.x, CLUB_MAIN_FLOOR_Y - 4f, count = 5, colorArgb = 0xFF64748B)
                    }
                    player.y = CLUB_MAIN_FLOOR_Y
                    player.vy = 0f
                    landed = true
                }
            }
            player.onGround = landed
        }

        // Solid puzzle gates:
        // 1. Alley Locked Gate (x = 690f): blocks main floor! Forces entering the first tunnel grate!
        if (!inTunnelZone && club.worldX < club.lockedAlleyGateX - 18f && nextWorldX > club.lockedAlleyGateX - 24f) {
            nextWorldX = club.lockedAlleyGateX - 24f
            if (frameTick % 75L == 0L) addFloatingText("¡Entra por el túnel ▼!", player.x, player.y - 115f, 0xFF67E8F9)
        }
        // 2. Alley right-side return blocker (prevent walking back into gate from inside Guardarropa)
        if (!inTunnelZone && club.worldX > club.lockedAlleyGateX + 18f && nextWorldX < club.lockedAlleyGateX + 26f) {
            nextWorldX = club.lockedAlleyGateX + 26f
        }
        // 3. Heavy Steel Blast Hatch (x = 3860f): blocks BOTH upper corridor AND tunnel until Palanca pulled!
        if (club.hatchOpenProgress < 0.75f) {
            if (club.worldX < club.blastHatchX - 18f && nextWorldX > club.blastHatchX - 26f) {
                nextWorldX = club.blastHatchX - 26f
                if (frameTick % 80L == 0L) addFloatingText("¡Jala la Palanca en el Salón VIP!", player.x, player.y - 115f, 0xFFFF4D94)
            }
        }
        // 4. Tunnel bounds (keep inside concrete tunnel walls!)
        if (inTunnelZone) {
            nextWorldX = nextWorldX.coerceIn(410f, 4490f)
        } else {
            nextWorldX = nextWorldX.coerceIn(95f, club.totalLength - 95f)
        }

        club.worldX = nextWorldX
        clubCameraX = (club.worldX - 420f).coerceIn(0f, (club.totalLength - WORLD_W).coerceAtLeast(0f))
        player.x = (club.worldX - clubCameraX).coerceIn(64f, WORLD_W - 64f)
        scrollOffset = clubCameraX
        chaseProgress = (club.worldX / club.exitDoorX).coerceIn(0f, 1f)

        // Partner closely shadows the leader through rooms & tunnels!
        val targetPartnerWorldX = (club.worldX - player.facing * 56f).coerceIn(65f, club.totalLength - 65f)
        val targetPartnerScreenX = (targetPartnerWorldX - clubCameraX).coerceIn(44f, WORLD_W - 44f)
        player.partnerX += (targetPartnerScreenX - player.partnerX) * min(1f, dt * 8f)
        player.partnerY += (player.y - player.partnerY) * min(1f, dt * 9f)

        // Stealth cover states:
        club.hiddenInCrowd = !inTunnelZone && player.y >= CLUB_MAIN_FLOOR_Y - 12f &&
            club.crowdZones.any { club.worldX in it.x..(it.x + it.width) }
        club.hiddenBehindCrate = !inTunnelZone && player.ducking && player.y >= CLUB_MAIN_FLOOR_Y - 12f &&
            club.crates.any { club.worldX in (it.x - 10f)..(it.x + it.width + 10f) }

        // Collect PASE VIP / Llave Maestra (on the Bodega high pipe platform!)
        if (!club.hasVipPass &&
            abs(club.worldX - club.vipPassX) < 58f &&
            abs(player.y - club.vipPassY) < 76f
        ) {
            club.hasVipPass = true
            audio.playCoinJingle()
            spawnDustBurst(player.x, player.y - 54f, count = 18, colorArgb = 0xFFFACC15)
            addFloatingText("¡PASE VIP!", player.x, player.y - 118f, 0xFFFACC15)
        }

        // Pull PALANCA DEL TÚNEL (on the Salón VIP catwalk!)
        if (!club.hasTunnelLever &&
            abs(club.worldX - club.leverX) < 62f &&
            abs(player.y - club.leverY) < 76f
        ) {
            club.hasTunnelLever = true
            screenShake = 11f
            audio.playParry()
            spawnDustBurst(player.x, player.y - 54f, count = 20, colorArgb = 0xFF4ADE80)
            addFloatingText("¡COMPUERTA ABIERTA!", player.x, player.y - 118f, 0xFF4ADE80)
        }

        // Reach Secret VIP Entrance Door!
        if (!inTunnelZone && abs(club.worldX - club.exitDoorX) < 72f && abs(player.y - CLUB_MAIN_FLOOR_Y) < 65f) {
            if (club.hasVipPass && club.hasTunnelLever) {
                triggerVictory()
                return
            } else if (frameTick % 85L == 0L) {
                addFloatingText("Falta Pase VIP o Palanca", player.x, player.y - 115f, 0xFFFF4D94)
            }
        }

        // Update patrolling guards: SPOT player -> ALERT (!) -> WIND UP -> THROW sparkling bottle!
        // NO random ceiling bottles anywhere!
        val isConcealed = club.insideTunnel || club.onLadder || club.hiddenInCrowd || club.hiddenBehindCrate
        club.guards.forEach { g ->
            g.alertTimer = max(0f, g.alertTimer - dt)
            g.throwCooldown = max(0f, g.throwCooldown - dt)

            val distForward = (club.worldX - g.x) * g.facing
            val sameElevation = abs(player.y - g.floorY) < 92f
            val canSeePlayer = !isConcealed && sameElevation && distForward in 18f..g.beamRange

            if (canSeePlayer) {
                g.alertLevel = min(1f, g.alertLevel + dt * 2.35f)
                g.alertTimer = 1.15f
                club.stealthAlert = max(club.stealthAlert, g.alertLevel)
                // Pause patrol to stare & wind up bottle throw!
                if (g.alertLevel >= 0.58f && g.throwCooldown <= 0f && g.throwWindupTimer <= 0f) {
                    g.throwWindupTimer = 0.44f
                    addFloatingText("¡TE VI!", (g.x - clubCameraX).coerceIn(80f, WORLD_W - 80f), g.floorY - 196f, 0xFFFF4D6D)
                }
            } else {
                g.alertLevel = max(0f, g.alertLevel - dt * 0.85f)
                if (g.throwWindupTimer <= 0f) {
                    g.x += g.facing * g.speed * dt
                    if (g.x <= g.minX) {
                        g.x = g.minX
                        g.facing = 1f
                    } else if (g.x >= g.maxX) {
                        g.x = g.maxX
                        g.facing = -1f
                    }
                }
            }

            if (g.throwWindupTimer > 0f) {
                g.throwWindupTimer = max(0f, g.throwWindupTimer - dt)
                if (g.throwWindupTimer <= 0f) {
                    // Launch a real parabolic sparkling glass bottle straight toward the player!
                    val gScreenX = g.x - clubCameraX
                    val handY = g.floorY - 122f
                    val dx = (player.x - gScreenX).coerceIn(-420f, 420f)
                    val flightT = 0.62f
                    val throwVx = (dx / flightT).coerceIn(-560f, 560f)
                    val targetY = (player.y - 42f)
                    val throwVy = ((targetY - handY) - 0.5f * 880f * flightT * flightT) / flightT
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.FALLING_BOTTLE,
                            x = gScreenX + g.facing * 32f,
                            y = handY,
                            vx = throwVx,
                            vy = throwVy.coerceIn(-520f, 40f),
                            width = 30f,
                            height = 50f,
                            rotSpeed = g.facing * 420f,
                            telegraphTime = 0f,
                            maxAge = 2.8f
                        )
                    )
                    audio.playDash()
                    g.throwCooldown = 1.65f
                }
            }

            // Direct bump contact if player runs straight into a guard!
            if (!isConcealed && sameElevation && abs(club.worldX - g.x) < 42f && player.invulnTimer <= 0f) {
                g.alertTimer = 1.2f
                g.alertLevel = 1f
                damagePlayer(g.x - clubCameraX)
            }
        }

        // Timed underground steam vents (visual hiss warning -> steam puff!)
        if (inTunnelZone && player.invulnTimer <= 0f) {
            for (vent in club.steamVents) {
                val cycle = (elapsedSec + vent.phaseOffset) % vent.period
                val isBursting = cycle in 2.35f..3.1f
                if (isBursting && abs(club.worldX - vent.x) < 38f && !player.shieldActive) {
                    damagePlayer(vent.x - clubCameraX)
                    break
                }
            }
        }

        // Allowing shooting to shatter thrown bottles mid-air!
        if (input.shootHeld && !player.shieldActive && player.fireCooldown <= 0f && !club.onLadder) {
            fireLeaderShot()
            player.fireCooldown = 0.2f
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 9: LA LLORONA (Night-only Folklore Boss)
    // -------------------------------------------------------------------------
    private fun updateLaLloronaBoss(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.66f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡LAMENTO HELADO!"
            screenShake = 16f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 120f, count = 22, colorArgb = 0xFF5EEAD4)
        } else if (boss.phaseNumber == 2 && ratio <= 0.34f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.95f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡FURIA DEL RÍO!"
            screenShake = 20f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 120f, count = 28, colorArgb = 0xFF38BDF8)
        }

        val speedMul = 1.3f + boss.phaseNumber * 0.55f
        boss.x = boss.baseX + sin(boss.animTime * speedMul) * 58f
        boss.y = GROUND_Y - 38f + cos(boss.animTime * (speedMul * 0.9f)) * 42f

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            when (step % 4) {
                0 -> {
                    // Expanding wailing shockwave arc!
                    boss.telegraphTimer = 0.55f
                    boss.telegraphLabel = "¡AY MIS HIJOS!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.LLORONA_WAIL,
                            x = boss.x - 85f,
                            y = GROUND_Y - 96f,
                            vx = -410f - boss.phaseNumber * 45f,
                            vy = 0f,
                            width = 64f,
                            height = 104f,
                            telegraphTime = 0.35f
                        )
                    )
                    boss.attackTimer = 1.55f
                }
                1 -> {
                    // Shower of glowing cyan spectral tears!
                    val tears = 2 + boss.phaseNumber
                    repeat(tears) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.GHOST_TEAR,
                                x = boss.x - 40f,
                                y = boss.y - 155f,
                                vx = -260f - i * 115f,
                                vy = -440f - (i % 2) * 55f,
                                width = 34f,
                                height = 40f
                            )
                        )
                    }
                    boss.attackTimer = 1.5f
                }
                2 -> {
                    // Parryable pink soul lantern!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.SOUL_LANTERN_PINK,
                            x = boss.x - 60f,
                            y = GROUND_Y - 145f,
                            vx = -310f,
                            vy = 0f,
                            width = 48f,
                            height = 54f,
                            parryable = true,
                            rotSpeed = 120f
                        )
                    )
                    boss.attackTimer = 1.35f
                }
                else -> {
                    // Low ghostly river mist waves rolling across the ground!
                    repeat(if (boss.phaseNumber >= 2) 2 else 1) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.MIST_WAVE,
                                x = boss.x - 70f + i * 170f,
                                y = GROUND_Y - 40f,
                                vx = -390f - boss.phaseNumber * 35f,
                                vy = 0f,
                                width = 74f,
                                height = 56f
                            )
                        )
                    }
                    boss.attackTimer = 1.5f
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 10: EL CHARRO NEGRO (Night-only Folklore Boss)
    // -------------------------------------------------------------------------
    private fun updateCharroNegroBoss(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.66f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡GALOPE SOMBRÍO!"
            screenShake = 18f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 130f, count = 24, colorArgb = 0xFFF97316)
        } else if (boss.phaseNumber == 2 && ratio <= 0.34f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.95f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡FUEGO DE MEDIANOCHE!"
            screenShake = 22f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 130f, count = 30, colorArgb = 0xFFFBBF24)
        }

        val speedMul = 1.6f + boss.phaseNumber * 0.6f
        boss.x = boss.baseX + sin(boss.animTime * speedMul) * 62f
        boss.y = GROUND_Y - abs(sin(boss.animTime * speedMul * 1.4f)) * 22f

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            when (step % 4) {
                0 -> {
                    // Spinning embroidered charro sombrero boomerang!
                    boss.telegraphTimer = 0.5f
                    boss.telegraphLabel = "¡SOMBRERO!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.SOMBRERO_BOOMERANG,
                            x = boss.x - 95f,
                            y = GROUND_Y - 118f,
                            vx = -520f - boss.phaseNumber * 40f,
                            vy = 0f,
                            width = 96f,
                            height = 38f,
                            rotSpeed = 480f,
                            maxAge = 4.6f
                        )
                    )
                    audio.playDash()
                    boss.attackTimer = 1.65f
                }
                1 -> {
                    // Fiery hoof shockwaves racing along the cobblestones!
                    repeat(if (boss.phaseNumber >= 2) 2 else 1) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.FIRE_HOOF_WAVE,
                                x = boss.x - 90f + i * 165f,
                                y = GROUND_Y - 48f,
                                vx = -450f - boss.phaseNumber * 40f,
                                vy = 0f,
                                width = 62f,
                                height = 84f
                            )
                        )
                    }
                    boss.attackTimer = 1.45f
                }
                2 -> {
                    // Parryable cursed golden coin!
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CURSED_COIN_PINK,
                            x = boss.x - 70f,
                            y = GROUND_Y - 150f,
                            vx = -345f,
                            vy = -170f,
                            width = 48f,
                            height = 48f,
                            parryable = true,
                            rotSpeed = 320f,
                            bouncesLeft = 3
                        )
                    )
                    boss.attackTimer = 1.35f
                }
                else -> {
                    // Golden crackling whip lash across mid-height!
                    boss.telegraphTimer = 0.45f
                    boss.telegraphLabel = "¡LATIGAZO!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CHARRO_WHIP,
                            x = boss.x - 85f,
                            y = GROUND_Y - 82f,
                            vx = -560f - boss.phaseNumber * 40f,
                            vy = 0f,
                            width = 96f,
                            height = 24f,
                            telegraphTime = 0.35f
                        )
                    )
                    audio.playBonk()
                    boss.attackTimer = 1.45f
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // LEVEL 11: ¡15 DE SEPTIEMBRE! (Revancha de Free Fire: Tocino vs Pingüino)
    // -------------------------------------------------------------------------
    private fun updateSeptiembreDuel(dt: Float) {
        val ratio = boss.hp / boss.maxHp
        if (boss.phaseNumber == 1 && ratio <= 0.66f) {
            boss.phaseNumber = 2
            boss.phaseTwo = true
            boss.phaseBurstTimer = 0.85f
            boss.telegraphTimer = 1.2f
            boss.telegraphLabel = "¡NO ME REVIVISTE!"
            screenShake = 16f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 100f, count = 22, colorArgb = 0xFF16A34A)
            addFloatingText("¡MANCO!", boss.x - 45f, boss.y - 190f, 0xFFFFD166)
        } else if (boss.phaseNumber == 2 && ratio <= 0.34f) {
            boss.phaseNumber = 3
            boss.phaseBurstTimer = 0.9f
            boss.telegraphTimer = 1.3f
            boss.telegraphLabel = "¡REVANCHA FINAL!"
            screenShake = 20f
            audio.playBonk()
            spawnDustBurst(boss.x, boss.y - 100f, count = 26, colorArgb = 0xFFDC2626)
            addFloatingText("¡VIVA MÉXICO!", boss.x - 65f, boss.y - 205f, 0xFF22C55E)
        }

        val speedMul = 1.9f + boss.phaseNumber * 0.55f
        boss.x = boss.baseX + sin(boss.animTime * speedMul) * 74f
        boss.y = GROUND_Y - abs(sin(boss.animTime * speedMul * 1.45f)) * 46f

        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val step = boss.attackStep++
            val quips = listOf("¡MANCO!", "¡NOOB!", "¡PUM!", "¡REVIVE!")
            when (step % 4) {
                0 -> {
                    // Flying cartoon red boxing glove jab!
                    boss.telegraphTimer = 0.45f
                    boss.telegraphLabel = "¡SOPAPO!"
                    addFloatingText(quips[step % quips.size], boss.x - 30f, boss.y - 155f, 0xFFEF4444)
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CARTOON_PUNCH,
                            x = boss.x - 68f,
                            y = GROUND_Y - 72f - (step % 2) * 58f,
                            vx = -520f - boss.phaseNumber * 42f,
                            vy = 0f,
                            width = 76f,
                            height = 54f,
                            telegraphTime = 0.30f
                        )
                    )
                    audio.playBonk()
                    boss.attackTimer = 1.45f
                }
                1 -> {
                    // Classic Free Fire frying pan boomerang!
                    boss.telegraphTimer = 0.45f
                    boss.telegraphLabel = "¡SARTÉN!"
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.FREEFIRE_PAN,
                            x = boss.x - 75f,
                            y = GROUND_Y - 122f,
                            vx = -500f - boss.phaseNumber * 35f,
                            vy = 0f,
                            width = 76f,
                            height = 48f,
                            rotSpeed = 520f,
                            maxAge = 4.4f
                        )
                    )
                    audio.playDash()
                    boss.attackTimer = 1.55f
                }
                2 -> {
                    // Parryable pink controller tossed after losing the match!
                    addFloatingText("¡REVIVE!", boss.x - 20f, boss.y - 165f, 0xFFF472B6)
                    hazards.add(
                        Hazard(
                            id = nextId++,
                            kind = HazardKind.CONTROLLER_PINK,
                            x = boss.x - 58f,
                            y = GROUND_Y - 145f,
                            vx = -335f,
                            vy = -175f,
                            width = 52f,
                            height = 36f,
                            parryable = true,
                            rotSpeed = 300f,
                            bouncesLeft = 3
                        )
                    )
                    boss.attackTimer = 1.35f
                }
                else -> {
                    // Mexican tricolor stomp shockwave(s) racing along the fiesta cobblestones!
                    repeat(if (boss.phaseNumber >= 2) 2 else 1) { i ->
                        hazards.add(
                            Hazard(
                                id = nextId++,
                                kind = HazardKind.TRICOLOR_CONF_WAVE,
                                x = boss.x - 72f + i * 165f,
                                y = GROUND_Y - 28f,
                                vx = -435f - boss.phaseNumber * 38f,
                                vy = 0f,
                                width = 72f,
                                height = 52f
                            )
                        )
                    }
                    audio.playFireworkPop()
                    boss.attackTimer = 1.45f
                }
            }
        }
    }

    private fun updateBullets(dt: Float) {
        val iter = bullets.iterator()
        while (iter.hasNext()) {
            val b = iter.next()
            val newX = b.x + b.vx * dt
            val newY = b.y + b.vy * dt
            val newLife = b.life - dt
            if (newLife <= 0f || newX < -80f || newX > WORLD_W + 80f || newY < -80f || newY > WORLD_H + 80f) {
                iter.remove()
                continue
            }
            val updated = b.copy(x = newX, y = newY, life = newLife)
            var hit = false

            if (level.isInfiltration) {
                // Club Mamitas Puebla has NO boss — shots harmlessly burst falling bottles!
                val hIter = hazards.iterator()
                while (hIter.hasNext()) {
                    val h = hIter.next()
                    if (h.kind == HazardKind.FALLING_BOTTLE && h.telegraphTime <= 0f &&
                        abs(updated.x - h.x) < h.width * 0.6f + updated.radius &&
                        abs(updated.y - h.y) < h.height * 0.6f + updated.radius
                    ) {
                        hit = true
                        spawnDustBurst(h.x, h.y, count = 10, colorArgb = 0xFF6EE7B7)
                        audio.playParry()
                        hIter.remove()
                        break
                    }
                }
            } else if (level.isChase) {
                // Hit Chatalixis / Abuelita Malice to push back & stun!
                val dogCenterX = boss.dogChaseX + 10f
                val dogCenterY = GROUND_Y - 78f
                if (abs(updated.x - dogCenterX) < 88f + updated.radius &&
                    abs(updated.y - dogCenterY) < 92f + updated.radius
                ) {
                    hit = true
                    boss.hitFlash = 1f
                    boss.dogChaseX = max(90f, boss.dogChaseX - updated.damage * 2.8f)
                    boss.dogStunTimer = max(boss.dogStunTimer, if (updated.damage >= 10f) 1.8f else 0.16f)
                    player.superMeter = min(100f, player.superMeter + if (updated.damage >= 10f) 0f else 1.8f)
                    audio.playHitBoss()
                    spawnDustBurst(updated.x, updated.y, count = 3, colorArgb = 0xFFF7C948)
                }
            } else {
                // Hit Taquero / Doña Marta boss hurtbox
                val hitMain = abs(updated.x - boss.x) < 78f + updated.radius &&
                    abs(updated.y - (boss.y - 105f)) < 118f + updated.radius
                val hitApprentice = boss.apprenticeVisible &&
                    abs(updated.x - boss.apprenticeX) < 55f + updated.radius &&
                    abs(updated.y - (GROUND_Y - 88f)) < 90f + updated.radius

                if (hitMain || hitApprentice) {
                    hit = true
                    boss.hitFlash = 1f
                    boss.hp = max(0f, boss.hp - updated.damage)
                    if (updated.damage < 10f) {
                        val lc = costumeFor(player.leader)
                        val exGain = if (lc == CostumeKind.GOKU || lc == CostumeKind.KASANE_TETO) 1.9f else 1.55f
                        player.superMeter = min(100f, player.superMeter + exGain)
                    }
                    audio.playHitBoss()
                    spawnDustBurst(updated.x, updated.y, count = 3, colorArgb = 0xFFF7C948)

                    if (boss.hp <= 0f) {
                        iter.remove()
                        triggerVictory()
                        return
                    }
                }
            }

            if (hit && updated.damage < 10f) {
                iter.remove()
            } else {
                // Keep EX wave piercing briefly if it's big, else remove
                if (hit && updated.damage >= 10f) {
                    iter.remove()
                } else {
                    val idx = bullets.indexOfFirst { it.id == b.id }
                    if (idx >= 0) bullets[idx] = updated
                }
            }
        }
    }

    private fun updateHazards(dt: Float) {
        val playerH = if (player.ducking) 46f else 84f
        val playerCenterY = player.y - playerH * 0.5f
        val playerHalfW = 22f
        val playerHalfH = playerH * 0.42f

        val iter = hazards.iterator()
        while (iter.hasNext()) {
            val h = iter.next()
            h.age += dt
            if (h.age >= h.maxAge) {
                iter.remove()
                continue
            }

            if (h.telegraphTime > 0f) {
                h.telegraphTime = max(0f, h.telegraphTime - dt)
                continue
            }

            h.rotation += h.rotSpeed * dt

            when (h.kind) {
                HazardKind.SALSA_DROP_RED, HazardKind.SALSA_DROP_GREEN,
                HazardKind.FLYING_CUP, HazardKind.DROOL_GLOB, HazardKind.SPARK_ARC,
                HazardKind.ANT_ACID_DROP, HazardKind.GHOST_TEAR, HazardKind.CHANCLA_SPIN -> {
                    h.vy += 940f * dt
                    h.x += h.vx * dt
                    h.y += h.vy * dt
                }
                HazardKind.FIREWORK_PINK, HazardKind.SOUL_LANTERN_PINK -> {
                    h.x += h.vx * dt
                    h.y += sin(h.age * 4.2f) * 90f * dt
                }
                HazardKind.CHILE_WAVE -> {
                    h.x += h.vx * dt
                    h.y += sin(h.age * 6.5f) * 185f * dt
                }
                HazardKind.LIME_PINK, HazardKind.RADISH_PINK, HazardKind.CHEWED_SLIPPER, HazardKind.ROLLING_TIRE,
                HazardKind.CURSED_COIN_PINK, HazardKind.SOAP_BAR_PINK, HazardKind.CONTROLLER_PINK -> {
                    h.vy += 680f * dt
                    h.x += h.vx * dt
                    h.y += h.vy * dt
                    if (h.y > GROUND_Y - h.height * 0.5f && h.bouncesLeft > 0) {
                        h.y = GROUND_Y - h.height * 0.5f
                        h.vy = -490f
                        h.bouncesLeft--
                    }
                }
                HazardKind.SOAP_BUBBLE_PINK -> {
                    h.x += h.vx * dt
                    h.y += sin(h.age * 3.8f) * 115f * dt
                }
                HazardKind.TOPE_BOOMERANG, HazardKind.SPATULA_BOOMERANG, HazardKind.SOMBRERO_BOOMERANG,
                HazardKind.FREEFIRE_PAN -> {
                    h.x += h.vx * dt
                    if (!h.returning && h.x < 170f) {
                        h.returning = true
                        h.vx = -h.vx * 0.92f
                    }
                    if (h.returning && h.x > boss.x + 120f) {
                        iter.remove()
                        continue
                    }
                }
                HazardKind.SPONGE_BOUNCE -> {
                    h.vy += 860f * dt
                    h.x += h.vx * dt
                    h.y += h.vy * dt
                    if (h.y > GROUND_Y - h.height * 0.5f) {
                        h.y = GROUND_Y - h.height * 0.5f
                        h.vy = -560f
                        h.bouncesLeft--
                    }
                    if (h.y < 140f) {
                        h.y = 140f
                        h.vy = abs(h.vy)
                    }
                }
                HazardKind.FALLING_BOTTLE -> {
                    h.vy += 880f * dt
                    h.x += h.vx * dt
                    h.y += h.vy * dt
                    val impactFloor = if (level.isInfiltration) CLUB_MAIN_FLOOR_Y else GROUND_Y
                    if (h.y >= impactFloor - 10f) {
                        spawnDustBurst(h.x, impactFloor - 8f, count = 12, colorArgb = 0xFF6EE7B7)
                        audio.playBonk()
                        iter.remove()
                        continue
                    }
                }
                HazardKind.TOPE_LID_FALL, HazardKind.CRACKER_RAIN, HazardKind.ANT_LEAP -> {
                    h.x += h.vx * dt
                    h.y += h.vy * dt
                    if (h.y >= GROUND_Y - 12f) {
                        spawnDustBurst(
                            h.x,
                            GROUND_Y - 8f,
                            count = 8,
                            colorArgb = when (h.kind) {
                                HazardKind.CRACKER_RAIN -> 0xFFFFD166
                                HazardKind.ANT_LEAP -> 0xFFB45309
                                else -> 0xFF81B2A2
                            }
                        )
                        iter.remove()
                        continue
                    }
                }
                else -> {
                    h.x += h.vx * dt
                    h.y += h.vy * dt
                }
            }

            if (h.x < -160f || h.x > WORLD_W + 220f || h.y > WORLD_H + 140f) {
                iter.remove()
                continue
            }

            // Parry check (generous Cuphead feel!)
            if (h.parryable && (player.parryWindowTimer > 0f || (player.vy > 0f && player.y < h.y + 18f))) {
                val dx = abs(player.x - h.x)
                val dy = abs(playerCenterY - h.y)
                if (dx < h.width * 0.78f + 36f && dy < h.height * 0.78f + 42f) {
                    // SUCCESSFUL PARRY!
                    parriesLanded++
                    player.vy = -730f
                    player.onGround = false
                    player.parryWindowTimer = 0f
                    player.invulnTimer = max(player.invulnTimer, 0.25f)
                    player.superMeter = min(100f, player.superMeter + 32f)
                    hitstopTimer = 0.068f
                    screenShake = 9f
                    audio.playParry()
                    spawnDustBurst(h.x, h.y, count = 14, colorArgb = 0xFFF25C9D)
                    addFloatingText("¡PARRY!", h.x, h.y - 36f, 0xFFF25C9D)
                    if (level.isChase) {
                        // Parry knocks Chatalixis far back!
                        boss.dogChaseX = max(90f, boss.dogChaseX - 65f)
                        boss.dogStunTimer = 1.1f
                    }
                    iter.remove()
                    continue
                }
            }

            // Damage / Shield-Block check against player hurtbox
            val hitX = abs(player.x - h.x) < playerHalfW + h.width * 0.36f
            val hitY = abs(playerCenterY - h.y) < playerHalfH + h.height * 0.36f
            if (hitX && hitY) {
                if (player.shieldActive) {
                    // Shield cleanly blocks the attack!
                    player.shieldEnergy = max(0f, player.shieldEnergy - 24f)
                    player.shieldFlashTimer = 0.2f
                    player.invulnTimer = max(player.invulnTimer, 0.22f)
                    screenShake = 6f
                    audio.playShieldBlock()
                    spawnDustBurst(h.x, h.y, count = 10, colorArgb = 0xFF7CE8FF)
                    addFloatingText("¡BLOQUEO!", player.x, player.y - 105f, 0xFF4BD1B4)
                    if (level == LevelId.PIROTECNIA || level == LevelId.HORMIGAS) {
                        // Fun mechanic: shield reflects a festive sparkler shot back at the kids / giant ants!
                        bullets.add(
                            PlayerBullet(
                                id = nextId++,
                                x = player.x + 34f,
                                y = playerCenterY,
                                vx = 1080f,
                                vy = 0f,
                                radius = 12f,
                                damage = 6.5f,
                                kind = BulletKind.SPARKLER_SHOT
                            )
                        )
                    }
                    if (player.shieldEnergy <= 0f) {
                        player.shieldActive = false
                        player.shieldBreakTimer = 1.6f
                        audio.playShieldBreak()
                    }
                    if (h.kind != HazardKind.CRATE_OBSTACLE &&
                        h.kind != HazardKind.CLOTHESLINE_LOW &&
                        h.kind != HazardKind.FLOWERPOT &&
                        h.kind != HazardKind.TRAFFIC_CONE &&
                        h.kind != HazardKind.SPEED_BUMP
                    ) {
                        iter.remove()
                    }
                } else {
                    damagePlayer(h.x)
                    if (h.kind != HazardKind.CRATE_OBSTACLE &&
                        h.kind != HazardKind.CLOTHESLINE_LOW &&
                        h.kind != HazardKind.FLOWERPOT &&
                        h.kind != HazardKind.TRAFFIC_CONE &&
                        h.kind != HazardKind.SPEED_BUMP
                    ) {
                        iter.remove()
                    }
                }
            }
            // Separate independent hurtbox check for AI companion!
            if (!level.isInfiltration && level != LevelId.DUELO_SEPTIEMBRE &&
                player.partnerHp > 0 && player.partnerInvulnTimer <= 0f
            ) {
                val pH = if (player.partnerDucking) 44f else 80f
                val pCenterY = player.partnerY - pH * 0.5f
                val pHitX = abs(player.partnerX - h.x) < 20f + h.width * 0.34f
                val pHitY = abs(pCenterY - h.y) < pH * 0.40f + h.height * 0.34f
                if (pHitX && pHitY) {
                    if (player.partnerShieldActive) {
                        player.partnerInvulnTimer = 0.45f
                        spawnDustBurst(h.x, h.y, count = 8, colorArgb = 0xFF7CE8FF)
                        addFloatingText("¡BLQ!", player.partnerX, player.partnerY - 96f, 0xFF4BD1B4)
                    } else {
                        player.partnerHp = max(0, player.partnerHp - 1)
                        player.partnerInvulnTimer = 1.25f
                        player.partnerVy = -260f
                        audio.playPlayerHurt()
                        spawnDustBurst(player.partnerX, player.partnerY - 40f, count = 10, colorArgb = 0xFFC8322D)
                        addFloatingText(
                            if (player.partnerHp <= 0) "¡K.O. COMPA!" else "¡UY!",
                            player.partnerX,
                            player.partnerY - 96f,
                            0xFFC8322D
                        )
                    }
                    if (h.kind != HazardKind.CRATE_OBSTACLE &&
                        h.kind != HazardKind.CLOTHESLINE_LOW &&
                        h.kind != HazardKind.FLOWERPOT &&
                        h.kind != HazardKind.TRAFFIC_CONE &&
                        h.kind != HazardKind.SPEED_BUMP
                    ) {
                        iter.remove()
                    }
                    continue
                }
            }
        }
    }

    private fun damagePlayer(sourceX: Float) {
        if (player.invulnTimer > 0f || player.buffInvulnTimer > 0f || phase != GamePhase.ACTIVE) return
        player.hp = max(0, player.hp - 1)
        player.invulnTimer = 1.35f
        hitstopTimer = 0.06f
        screenShake = 15f
        player.vy = -340f
        player.vx = if (player.x >= sourceX) 260f else -260f
        audio.playPlayerHurt()
        if (level == LevelId.TIENDITA && !boss.hasCocaCola && boss.money > 10) {
            boss.money = max(10, boss.money - 10)
            spawnDustBurst(player.x, player.y - 68f, count = 10, colorArgb = 0xFFFFD166)
            addFloatingText("-$10", player.x, player.y - 115f, 0xFFFFD166)
        } else {
            spawnDustBurst(player.x, player.y - 45f, count = 12, colorArgb = 0xFFC8322D)
            addFloatingText("¡AY!", player.x, player.y - 100f, 0xFFC8322D)
        }

        if (player.hp <= 0) {
            if (!level.isInfiltration && level != LevelId.DUELO_SEPTIEMBRE && player.partnerHp > 0) {
                // Auto-swap control to the surviving companion!
                swapDuo()
                addFloatingText("¡RELEVO!", player.x, player.y - 142f, 0xFF4ADE80)
            } else {
                phase = GamePhase.DEFEAT
                audio.playDefeat()
                onResult(level, false, RankGrade.C, elapsedSec, parriesLanded)
            }
        } else if (localRelayEnabled && (level.isInfiltration || level == LevelId.DUELO_SEPTIEMBRE || player.partnerHp > 0)) {
            // Local 2P relay mode: hand control to the next player on hit!
            swapDuo()
            addFloatingText("¡RELEVO!", player.x, player.y - 142f, 0xFFFFB703)
        }
    }

    private fun triggerVictory() {
        phase = GamePhase.BOSS_DEFEAT_CINEMATIC
        defeatCinematicTimer = 0f
        boss.defeatProgress = 0f
        hitstopTimer = 0.11f
        screenShake = 22f
        finalRank = RankGrade.from(player.hp, player.maxHp, elapsedSec, parriesLanded)
        hazards.clear()
        bullets.clear()
        spawnDustBurst(
            if (level.isChase) player.x else boss.x,
            if (level.isChase) player.y - 60f else boss.y - 110f,
            count = 32,
            colorArgb = 0xFFF7C948
        )
        audio.playBossKo()
    }

    private fun stageDustColor(): Long = when (level) {
        LevelId.TAQUEROS -> 0xFFFFD89B
        LevelId.MAMA_TOPE -> 0xFFC5F4FF
        LevelId.CHATALIXIS -> 0xFFE2E8F0
        LevelId.PIROTECNIA -> 0xFFFFB8D2
        LevelId.TIENDITA -> 0xFFFFD166
        LevelId.HORMIGAS -> 0xFFD97706
        LevelId.ABUELITA_MALICE -> 0xFFFBCFE8
        LevelId.CLUB_MAMITAS -> 0xFF67E8F9
        LevelId.LA_LLORONA -> 0xFF99F6E4
        LevelId.CHARRO_NEGRO -> 0xFFFB923C
        LevelId.DUELO_SEPTIEMBRE -> 0xFF22C55E
    }

    private fun spawnDustBurst(x: Float, y: Float, count: Int, colorArgb: Long) {
        repeat(count) {
            val angle = Random.nextFloat() * 6.283f
            val speed = 80f + Random.nextFloat() * 240f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 60f,
                    size = 7f + Random.nextFloat() * 11f,
                    colorArgb = colorArgb,
                    maxAge = 0.25f + Random.nextFloat() * 0.28f
                )
            )
        }
    }

    private fun addFloatingText(text: String, x: Float, y: Float, colorArgb: Long) {
        floatingTexts.add(FloatingText(text = text, x = x, y = y, colorArgb = colorArgb))
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.age += dt
            if (p.age >= p.maxAge) {
                iter.remove()
            } else {
                p.vy += p.gravity * dt
                p.x += p.vx * dt
                p.y += p.vy * dt
            }
        }
    }

    private fun updateFloatingTexts(dt: Float) {
        val iter = floatingTexts.iterator()
        while (iter.hasNext()) {
            val t = iter.next()
            t.age += dt
            if (t.age >= t.maxAge) {
                iter.remove()
            } else {
                t.y -= 72f * dt
            }
        }
    }

    fun snapshot(): GameSnapshot = GameSnapshot(
        level = level,
        phase = phase,
        leader = player.leader,
        hp = player.hp,
        maxHp = player.maxHp,
        superMeter = player.superMeter,
        shieldEnergy = player.shieldEnergy,
        shieldBroken = player.shieldBreakTimer > 0f,
        bossHpRatio = if (boss.maxHp > 0f) (boss.hp / boss.maxHp).coerceIn(0f, 1f) else 0f,
        chaseProgress = chaseProgress,
        errandStage = boss.errandStage,
        money = boss.money,
        hasCocaCola = boss.hasCocaCola,
        storeCinematicProgress = boss.storeCinematicProgress,
        phaseTwo = boss.phaseTwo,
        phaseNumber = boss.phaseNumber,
        bossDefeatProgress = boss.defeatProgress,
        elapsedSec = elapsedSec,
        parries = parriesLanded,
        rank = finalRank,
        introProgress = (introTimer / introDuration).coerceIn(0f, 1f),
        frameTick = frameTick,
        clubHasVipPass = club.hasVipPass,
        clubHasLever = club.hasTunnelLever,
        clubHidden = club.hiddenInCrowd || club.hiddenBehindCrate,
        clubInTunnel = club.insideTunnel,
        clubAlert = club.stealthAlert,
        partnerHp = player.partnerHp,
        partnerMaxHp = player.partnerMaxHp,
        partnerAlive = player.partnerHp > 0,
        activeBuffLabel = player.activeBuffLabel
    )
}
