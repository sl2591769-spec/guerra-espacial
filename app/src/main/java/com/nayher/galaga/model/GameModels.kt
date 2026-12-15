package com.nayher.galaga.model

enum class GameStatus { MENU, PLAYING, PAUSED, GAME_OVER, VICTORY, INSTRUCTIONS, RECORDS, SETTINGS }
enum class EnemyKind(val hp: Int, val points: Int, val speed: Float) {
    BASIC(1, 100, 0.16f), FAST(1, 160, 0.28f), ARMORED(3, 300, 0.10f), HUNTER(2, 220, 0.19f)
}
enum class PowerUpKind { RAPID_FIRE, SHIELD, TRIPLE_SHOT, EXTRA_LIFE }

data class Player(val x: Float = .5f, val y: Float = .86f, val lives: Int = 3, val shieldSeconds: Float = 0f, val rapidSeconds: Float = 0f, val tripleSeconds: Float = 0f)
data class Enemy(val id: Long, val x: Float, val y: Float, val kind: EnemyKind, val hp: Int, val direction: Float = 1f, val phase: Float = 0f)
data class Projectile(val id: Long, val x: Float, val y: Float, val fromPlayer: Boolean, val vx: Float = 0f, val vy: Float = 0f, val damage: Int = 1)
data class PowerUp(val id: Long, val x: Float, val y: Float, val kind: PowerUpKind)
data class Explosion(val id: Long, val x: Float, val y: Float, val lifeSeconds: Float = .32f)
data class Boss(val x: Float = .5f, val y: Float = .16f, val hp: Int = 80, val maxHp: Int = 80, val phase: Int = 1, val direction: Float = 1f, val attackTimer: Float = 0f)
data class GameRecord(val date: Long, val score: Int, val level: Int, val enemiesDefeated: Int, val durationSeconds: Int)
data class GameSnapshot(
    val status: GameStatus = GameStatus.MENU,
    val player: Player = Player(),
    val enemies: List<Enemy> = emptyList(),
    val projectiles: List<Projectile> = emptyList(),
    val powerUps: List<PowerUp> = emptyList(),
    val explosions: List<Explosion> = emptyList(),
    val boss: Boss? = null,
    val score: Int = 0,
    val bestScore: Int = 0,
    val level: Int = 1,
    val enemiesDefeated: Int = 0,
    val elapsedSeconds: Int = 0,
    val elapsedTime: Float = 0f,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true
)
