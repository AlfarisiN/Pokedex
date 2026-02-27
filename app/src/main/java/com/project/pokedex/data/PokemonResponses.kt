package com.project.pokedex.data

data class PokemonListResponse(
    val results: List<PokemonResultDto>
)

data class PokemonResultDto(
    val name: String,
    val url: String
)

data class PokemonDetailResponse(
    val name: String,
    val abilities: List<PokemonAbilityEntryDto>
)

data class PokemonAbilityEntryDto(
    val ability: NamedApiResourceDto
)

data class NamedApiResourceDto(
    val name: String
)

