package com.personal.despiertaya.data.local

import androidx.room.TypeConverter
import com.personal.despiertaya.data.model.ChallengeType
import com.personal.despiertaya.data.model.MathDifficulty

class Converters {
    @TypeConverter
    fun fromChallengeType(value: ChallengeType): String = value.name

    @TypeConverter
    fun toChallengeType(value: String): ChallengeType =
        runCatching { ChallengeType.valueOf(value) }.getOrDefault(ChallengeType.MATH)

    @TypeConverter
    fun fromMathDifficulty(value: MathDifficulty): String = value.name

    @TypeConverter
    fun toMathDifficulty(value: String): MathDifficulty =
        runCatching { MathDifficulty.valueOf(value) }.getOrDefault(MathDifficulty.EASY)
}
