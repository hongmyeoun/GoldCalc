package com.hongmyeoun.goldcalc.di.room

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterDB
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterDao
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CharacterRoomDBModule {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 새로운 Character_new 테이블 생성
            db.execSQL(
                """
            CREATE TABLE Character_new (
                name TEXT PRIMARY KEY NOT NULL,
                itemLevel TEXT NOT NULL,
                className TEXT NOT NULL,
                serverName TEXT NOT NULL,
                weeklyGold INTEGER NOT NULL,
                plusGold TEXT NOT NULL DEFAULT '0',
                minusGold TEXT NOT NULL DEFAULT '0',
                goldCheck INTEGER NOT NULL DEFAULT 0,
                earnGold INTEGER NOT NULL DEFAULT 0,
                guildName TEXT,
                title TEXT,
                characterLevel INTEGER NOT NULL DEFAULT 0,
                expeditionLevel INTEGER NOT NULL DEFAULT 0,
                pvpGradeName TEXT NOT NULL,
                townLevel INTEGER,
                townName TEXT NOT NULL,
                characterImage TEXT,
                avatarImage INTEGER NOT NULL DEFAULT 1,
                arkPassiveEvolution INTEGER NOT NULL DEFAULT 0,
                arkPassiveEnlightenment INTEGER NOT NULL DEFAULT 0,
                arkPassiveLeap INTEGER NOT NULL DEFAULT 0,
                checkList TEXT NOT NULL,
                raidPhaseInfo TEXT NOT NULL
            )
        """.trimIndent()
            )

            // 기존 Character 테이블에서 데이터 복사
            db.execSQL(
                """
            INSERT INTO Character_new
            SELECT * FROM character
        """
            )

            // 기존 Character 테이블 삭제
            db.execSQL("DROP TABLE character")

            // 새로 만든 테이블의 이름을 Character로 변경
            db.execSQL("ALTER TABLE Character_new RENAME TO character")
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE character ADD COLUMN combatPower TEXT NOT NULL DEFAULT ''")
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. 새로운 스키마에 맞춘 임시 테이블 생성 (아크 패시브 3개 컬럼 제외)
            db.execSQL(
                """
                CREATE TABLE Character_new (
                    name TEXT PRIMARY KEY NOT NULL,
                    itemLevel TEXT NOT NULL,
                    combatPower TEXT NOT NULL,
                    className TEXT NOT NULL,
                    serverName TEXT NOT NULL,
                    weeklyGold INTEGER NOT NULL,
                    plusGold TEXT NOT NULL,
                    minusGold TEXT NOT NULL,
                    goldCheck INTEGER NOT NULL,
                    earnGold INTEGER NOT NULL,
                    guildName TEXT,
                    title TEXT,
                    characterLevel INTEGER NOT NULL,
                    expeditionLevel INTEGER NOT NULL,
                    pvpGradeName TEXT NOT NULL,
                    townLevel INTEGER,
                    townName TEXT NOT NULL,
                    characterImage TEXT,
                    avatarImage INTEGER NOT NULL DEFAULT 0,
                    checkList TEXT NOT NULL,
                    raidPhaseInfo TEXT NOT NULL
                )
                """.trimIndent()
            )

            // 2. 기존 데이터 복사 (기존 avatarImage: 1(true) -> 0(아바타), 0(false) -> 1(일러스트1)로 변환)
            db.execSQL(
                """
                INSERT INTO Character_new (
                    name, itemLevel, combatPower, className, serverName,
                    weeklyGold, plusGold, minusGold, goldCheck, earnGold,
                    guildName, title, characterLevel, expeditionLevel, pvpGradeName,
                    townLevel, townName, characterImage, avatarImage, checkList, raidPhaseInfo
                )
                SELECT 
                    name, itemLevel, combatPower, className, serverName,
                    weeklyGold, plusGold, minusGold, goldCheck, earnGold,
                    guildName, title, characterLevel, expeditionLevel, pvpGradeName,
                    townLevel, townName, characterImage,
                    CASE WHEN avatarImage = 1 THEN 0 ELSE 1 END,
                    checkList, raidPhaseInfo
                FROM character
                """.trimIndent()
            )

            // 3. 기존 테이블 삭제 후 새 테이블 이름 변경
            db.execSQL("DROP TABLE character")
            db.execSQL("ALTER TABLE Character_new RENAME TO character")
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE character ADD COLUMN boundWeeklyGold INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE character ADD COLUMN boundEarnGold INTEGER NOT NULL DEFAULT 0")
        }
    }

    private val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE character ADD COLUMN boundPlusGold TEXT NOT NULL DEFAULT '0'")
            db.execSQL("ALTER TABLE character ADD COLUMN boundMinusGold TEXT NOT NULL DEFAULT '0'")
        }
    }

    private val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE character ADD COLUMN etcSetting TEXT NOT NULL DEFAULT '{}'")
        }
    }

    @Provides
    @Singleton // synchronized와 유사효과
    fun provideCharacterDB(@ApplicationContext appContext: Context): CharacterDB {
        return Room.databaseBuilder(
            context = appContext,
            klass = CharacterDB::class.java,
            name = "character.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .build()
    }

    @Provides
    @Singleton
    fun provideCharacterDao(characterDB: CharacterDB): CharacterDao {
        return characterDB.characterDao()
    }

    @Provides
    @Singleton
    fun provideCharacterRepository(characterDao: CharacterDao): CharacterRepository {
        return CharacterRepository(characterDao)
    }
}