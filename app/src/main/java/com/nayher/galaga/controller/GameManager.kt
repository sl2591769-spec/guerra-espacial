package com.nayher.galaga.controller

import com.nayher.galaga.model.*
import kotlin.math.abs
import kotlin.random.Random

/** Owns all gameplay rules. UI only renders immutable snapshots and forwards input. */
class GameManager {
    private var nextId = 0L
    private var state = GameSnapshot()
    private var fireTimer = 0f
    private var spawnTimer = 0f
    private var invulnerableTimer = 0f
    private var bossSpawnedForLevel = -1
    private var levelElapsed = 0f

    fun snapshot(): GameSnapshot = state
    fun setBestScore(value: Int) { state = state.copy(bestScore = maxOf(value, state.bestScore)) }
    fun setAudio(sound: Boolean, music: Boolean) { state = state.copy(soundEnabled = sound, musicEnabled = music) }

    fun start() {
        nextId = 0L; fireTimer = 0f; spawnTimer = 0f; invulnerableTimer = 1.5f
        bossSpawnedForLevel = -1; levelElapsed = 0f
        state = GameSnapshot(status = GameStatus.PLAYING, player = Player(), bestScore = state.bestScore,
            soundEnabled = state.soundEnabled, musicEnabled = state.musicEnabled)
        spawnWave()
    }
    fun pause() { if (state.status == GameStatus.PLAYING) state = state.copy(status = GameStatus.PAUSED) }
    fun resume() { if (state.status == GameStatus.PAUSED) state = state.copy(status = GameStatus.PLAYING) }
    fun movePlayer(x: Float, y: Float) {
        if (state.status == GameStatus.PLAYING) state = state.copy(player = state.player.copy(x = x.coerceIn(.06f,.94f), y = y.coerceIn(.58f,.92f)))
    }
    fun fire(): Boolean {
        if (state.status != GameStatus.PLAYING || fireTimer > 0f) return false
        val p = state.player
        val shots = if (p.tripleSeconds > 0f) listOf(-.045f, 0f, .045f) else listOf(0f)
        state = state.copy(projectiles = state.projectiles + shots.map { Projectile(id(), p.x + it, p.y - .045f, true, vy = -.92f) })
        fireTimer = if (p.rapidSeconds > 0f) .12f else .28f
        return true
    }
    fun update(dtRaw: Float) {
        if (state.status != GameStatus.PLAYING) return
        val dt = dtRaw.coerceIn(.001f,.05f)
        levelElapsed += dt; fireTimer = (fireTimer-dt).coerceAtLeast(0f); invulnerableTimer = (invulnerableTimer-dt).coerceAtLeast(0f)
        var p = state.player.copy(shieldSeconds = (state.player.shieldSeconds-dt).coerceAtLeast(0f),
            rapidSeconds = (state.player.rapidSeconds-dt).coerceAtLeast(0f), tripleSeconds = (state.player.tripleSeconds-dt).coerceAtLeast(0f))
        var enemies = state.enemies.map { e ->
            when (e.kind) {
                EnemyKind.BASIC -> e.copy(y=e.y+EnemyKind.BASIC.speed*dt, x=(e.x + .025f*kotlin.math.sin(levelElapsed*2+e.phase)*dt).coerceIn(.04f,.96f))
                EnemyKind.FAST -> e.copy(y=e.y+EnemyKind.FAST.speed*dt, x=(e.x + e.direction*.18f*dt).let { if(it<.05f || it>.95f) e.x else it }, direction=if(e.x<.06f || e.x>.94f) -e.direction else e.direction)
                EnemyKind.ARMORED -> e.copy(y=e.y+EnemyKind.ARMORED.speed*dt, x=(e.x + .06f*kotlin.math.sin(levelElapsed+e.phase)*dt).coerceIn(.05f,.95f))
                EnemyKind.HUNTER -> {
                    val dx=(p.x-e.x).coerceIn(-.4f,.4f)
                    e.copy(x=(e.x+dx*.22f*dt).coerceIn(.05f,.95f), y=e.y+EnemyKind.HUNTER.speed*dt)
                }
            }
        }
        var shots = state.projectiles.map { it.copy(x=it.x+it.vx*dt, y=it.y+it.vy*dt) }
            .filter { it.y in -.08f..1.08f && it.x in -.1f..1.1f }
        var powerUps = state.powerUps.map { it.copy(y=it.y+.12f*dt) }.filter { it.y<1.05f }
        var explosions = state.explosions.map { it.copy(lifeSeconds=it.lifeSeconds-dt) }.filter { it.lifeSeconds>0f }
        var boss = state.boss
        var score = state.score
        var defeated = state.enemiesDefeated

        // Player projectiles hit normal enemies and the boss.
        val consumed = mutableSetOf<Long>()
        val deadEnemies = mutableSetOf<Long>()
        enemies.forEach { e ->
            val hit = shots.firstOrNull { it.fromPlayer && it.id !in consumed && overlap(it.x,it.y,e.x,e.y,.035f,.04f) }
            if (hit != null) {
                consumed += hit.id
                if (e.hp<=1) { deadEnemies += e.id; score += e.kind.points; defeated++ }
                else enemies = enemies.map { if(it.id==e.id) it.copy(hp=it.hp-1) else it }
                if (Random.nextFloat()<.13f) powerUps = powerUps + PowerUp(id(),e.x,e.y,PowerUpKind.entries.random())
            }
        }
        deadEnemies.forEach { deadId -> enemies.firstOrNull { it.id==deadId }?.let { explosions=explosions+Explosion(id(),it.x,it.y) } }
        enemies = enemies.filterNot { it.id in deadEnemies }
        if (boss != null) {
            val hit = shots.firstOrNull { it.fromPlayer && it.id !in consumed && overlap(it.x,it.y,boss!!.x,boss!!.y,.16f,.11f) }
            if (hit != null) {
                consumed += hit.id
                val damage = if (abs(hit.x-boss!!.x)<.035f) 3 else 1
                boss = boss!!.copy(hp=(boss!!.hp-damage).coerceAtLeast(0))
            }
        }
        shots = shots.filterNot { it.id in consumed }

        // Enemy projectiles and contact damage.
        val enemyHits = shots.filter { !it.fromPlayer && overlap(it.x,it.y,p.x,p.y,.045f,.04f) }
        shots = shots.filterNot { it in enemyHits }
        val contact = enemies.any { overlap(it.x,it.y,p.x,p.y,.045f,.045f) }
        if ((enemyHits.isNotEmpty() || contact) && invulnerableTimer<=0f && p.shieldSeconds<=0f) {
            p = p.copy(lives=p.lives-1); invulnerableTimer=1.2f
            if (p.lives<=0) { state=state.copy(status=GameStatus.GAME_OVER, player=p, score=score, bestScore=maxOf(state.bestScore,score), enemiesDefeated=defeated, elapsedTime=state.elapsedTime+dt); return }
        }
        // Collect power-ups.
        val collected = powerUps.filter { overlap(it.x,it.y,p.x,p.y,.055f,.05f) }
        collected.forEach { item -> p = when(item.kind) {
            PowerUpKind.RAPID_FIRE -> p.copy(rapidSeconds=10f)
            PowerUpKind.SHIELD -> p.copy(shieldSeconds=8f)
            PowerUpKind.TRIPLE_SHOT -> p.copy(tripleSeconds=10f)
            PowerUpKind.EXTRA_LIFE -> p.copy(lives=(p.lives+1).coerceAtMost(5))
        } }
        powerUps = powerUps.filterNot { it in collected }

        // Boss movement, multi-pattern attacks and phase change.
        if (boss != null) {
            val b=boss!!
            val phase=if(b.hp<=b.maxHp/2) 2 else 1
            var timer=b.attackTimer-dt
            if(timer<=0f) {
                val offsets=if(phase==1) listOf(0f) else listOf(-.12f,0f,.12f)
                shots = shots + offsets.map { Projectile(id(),b.x+it,b.y+.07f,false,vx=it*.22f,vy=.32f+phase*.07f) }
                timer=if(phase==1) 1.1f else .62f
            }
            val nx=b.x+b.direction*(if(phase==1) .16f else .25f)*dt
            boss=b.copy(x=nx.coerceIn(.18f,.82f),direction=if(nx<.18f||nx>.82f)-b.direction else b.direction,phase=phase,attackTimer=timer)
            if(boss!!.hp<=0) {
                score+=2500
                explosions=explosions+Explosion(id(),boss!!.x,boss!!.y,.8f)
                boss=null
                if (state.level >= 10) {
                    state=state.copy(status=GameStatus.VICTORY, player=p, score=score, bestScore=maxOf(state.bestScore,score), enemiesDefeated=defeated, explosions=explosions, elapsedTime=state.elapsedTime+dt)
                } else {
                    state=state.copy(player=p, score=score, bestScore=maxOf(state.bestScore,score), enemiesDefeated=defeated, boss=null, explosions=explosions)
                    nextLevel()
                }
                return
            }
        } else if (state.level%5==0 && bossSpawnedForLevel!=state.level) {
            boss=Boss(); bossSpawnedForLevel=state.level
        }

        // Periodic enemy fire and spawn pacing.
        spawnTimer+=dt
        if(spawnTimer>maxOf(.45f,1.5f-state.level*.035f) && enemies.isNotEmpty()) {
            val shooter=enemies.random()
            shots=shots+Projectile(id(),shooter.x,shooter.y+.025f,false,vy=.27f+state.level*.008f)
            spawnTimer=0f
        }
        if(enemies.any { it.y>.98f }) {
            if(invulnerableTimer<=0f && p.shieldSeconds<=0f) { p=p.copy(lives=p.lives-1); invulnerableTimer=1f }
            enemies=enemies.filter { it.y<=.98f }
        }
        if(p.lives<=0) { state=state.copy(status=GameStatus.GAME_OVER,player=p,score=score,bestScore=maxOf(state.bestScore,score),enemiesDefeated=defeated,elapsedTime=state.elapsedTime+dt); return }
        if(enemies.isEmpty() && boss==null) {
            state=state.copy(player=p,projectiles=shots,powerUps=powerUps,explosions=explosions,score=score,enemiesDefeated=defeated)
            nextLevel(); return
        }
        state=state.copy(player=p,enemies=enemies,projectiles=shots,powerUps=powerUps,explosions=explosions,boss=boss,score=score,
            bestScore=maxOf(state.bestScore,score),enemiesDefeated=defeated,elapsedSeconds=state.elapsedSeconds+if(levelElapsed%1f<dt)1 else 0,elapsedTime=state.elapsedTime+dt)
    }
    private fun nextLevel() { state=state.copy(level=state.level+1,enemies=emptyList()); levelElapsed=0f; spawnWave() }
    private fun spawnWave() {
        val count=(5+state.level*2).coerceAtMost(24)
        val kinds=EnemyKind.entries
        state=state.copy(enemies=List(count) { i ->
            val kind=if(state.level==1) EnemyKind.BASIC else kinds[Random.nextInt(minOf(kinds.size,1+state.level/2))]
            Enemy(id(),.08f+Random.nextFloat()*.84f,.06f+Random.nextFloat()*.28f,kind,kind.hp,phase=Random.nextFloat()*6f)
        })
    }
    private fun id()=++nextId
    private fun overlap(ax:Float,ay:Float,bx:Float,by:Float,rx:Float,ry:Float)=abs(ax-bx)<rx && abs(ay-by)<ry
}
