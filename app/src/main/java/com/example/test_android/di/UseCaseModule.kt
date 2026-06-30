package com.example.test_android.di

import com.example.test_android.domain.usecase.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class UseCaseModule {

    @Binds
    @ViewModelScoped
    abstract fun bindGetNotesUseCase(
        impl: GetNotesUseCaseImpl
    ): GetNotesUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindSaveNoteUseCase(
        impl: SaveNoteUseCaseImpl
    ): SaveNoteUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindDeleteNoteUseCase(
        impl: DeleteNoteUseCaseImpl
    ): DeleteNoteUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindGetNoteByIdUseCase(
        impl: GetNoteByIdUseCaseImpl
    ): GetNoteByIdUseCase
}
