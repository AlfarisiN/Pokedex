package com.project.pokedex.domain.repository

import com.project.pokedex.domain.model.PokemonDetailDomainModel
import com.project.pokedex.domain.model.PokemonDomainModel
import com.project.pokedex.domain.model.UserDomainModel

interface Repository {
    suspend fun register(user: UserDomainModel, password: String)
    suspend fun login(email: String, password: String): Boolean
    suspend fun getLoggedUser(): UserDomainModel?
    suspend fun logout()
    suspend fun getPokemonList(offset: Int): List<PokemonDomainModel>
    suspend fun getPokemonDetail(name: String): PokemonDetailDomainModel
    suspend fun searchPokemon(name: String): PokemonDetailDomainModel
}