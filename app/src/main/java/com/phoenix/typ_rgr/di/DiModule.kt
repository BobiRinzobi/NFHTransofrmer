package com.phoenix.typ_rgr.di

import com.phoenix.typ_rgr.data.parser.GrammarParser
import com.phoenix.typ_rgr.data.repository.GrammarRepositoryImpl
import com.phoenix.typ_rgr.data.repository.ResultRepositoryImpl
import com.phoenix.typ_rgr.domain.repository.GrammarRepository
import com.phoenix.typ_rgr.domain.repository.ResultRepository
import com.phoenix.typ_rgr.domain.service.ChainGenerator
import com.phoenix.typ_rgr.domain.service.NfhTransformer
import com.phoenix.typ_rgr.domain.service.GrammarValidator
import com.phoenix.typ_rgr.domain.usecase.CompareChainsUseCase
import com.phoenix.typ_rgr.domain.usecase.ConvertToNFHUseCase
import com.phoenix.typ_rgr.domain.usecase.GenerateChainsUseCase
import com.phoenix.typ_rgr.domain.usecase.ParseGrammarUseCase
import com.phoenix.typ_rgr.domain.usecase.SaveResultUseCase
import com.phoenix.typ_rgr.domain.usecase.ValidateGrammarUseCase
import com.phoenix.typ_rgr.presentation.presenter.CalculationViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { GrammarParser() }
    single<GrammarRepository> { GrammarRepositoryImpl(get()) }
    single<ResultRepository> { ResultRepositoryImpl(get()) }

    single { GrammarValidator() }
    single { NfhTransformer() }
    single { ChainGenerator() }

    factory { ParseGrammarUseCase(get()) }
    factory { ValidateGrammarUseCase(get()) }
    factory { ConvertToNFHUseCase(get()) }
    factory { GenerateChainsUseCase(get()) }
    factory { CompareChainsUseCase() }
    factory { SaveResultUseCase(get()) }

    viewModel {
        CalculationViewModel(
            parseGrammar = get(),
            validateGrammar = get(),
            convertToNfh = get(),
            generateChains = get(),
            compareChains = get(),
            saveResult = get(),
        )
    }
}
