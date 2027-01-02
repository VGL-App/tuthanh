package com.vglstudio.tuthanh.core.exercise.di

import com.vglstudio.tuthanh.core.exercise.pinyin.DataStorePinyinPreference
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface PinyinModule {
    @Binds
    fun bindPinyinPreference(impl: DataStorePinyinPreference): PinyinPreference
}
