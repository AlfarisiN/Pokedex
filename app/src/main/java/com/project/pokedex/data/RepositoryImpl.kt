package com.project.pokedex.data

import com.couchbase.lite.DataSource
import com.couchbase.lite.Database
import com.couchbase.lite.Expression
import com.couchbase.lite.MutableArray
import com.couchbase.lite.MutableDocument
import com.couchbase.lite.Ordering
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.couchbase.lite.UnitOfWork
import com.project.pokedex.domain.model.PokemonDetailDomainModel
import com.project.pokedex.domain.model.PokemonDomainModel
import com.project.pokedex.domain.model.UserDomainModel
import com.project.pokedex.domain.repository.Repository
import java.security.MessageDigest
import java.util.Locale

class RepositoryImpl(
    private val api: ApiServices,
    private val db: Database
) : Repository {

    override suspend fun register(user: UserDomainModel, password: String) {
        val docId = "user::${user.email}"
        val existing = db.getDocument(docId)
        if (existing != null) {
            throw IllegalStateException("User already exists")
        }

        val hash = hashPassword(password)
        val doc = MutableDocument(docId)
            .setString("type", "user")
            .setString("email", user.email)
            .setString("name", user.name)
            .setString("passwordHash", hash)

        db.save(doc)
    }

    override suspend fun login(email: String, password: String): Boolean {
        val docId = "user::$email"
        val doc = db.getDocument(docId) ?: return false

        val storedHash = doc.getString("passwordHash") ?: return false
        val inputHash = hashPassword(password)
        if (storedHash != inputHash) {
            return false
        }

        val sessionDoc = MutableDocument("session::currentUser")
            .setString("email", email)
        db.save(sessionDoc)

        return true
    }

    override suspend fun getLoggedUser(): UserDomainModel? {
        val session = db.getDocument("session::currentUser") ?: return null
        val email = session.getString("email") ?: return null

        val userDoc = db.getDocument("user::$email") ?: return null
        val name = userDoc.getString("name") ?: return null

        return UserDomainModel(email = email, name = name)
    }

    override suspend fun logout() {
        val session = db.getDocument("session::currentUser") ?: return
        db.delete(session)
    }

    override suspend fun getPokemonList(offset: Int): List<PokemonDomainModel> {
        return try {
            val response = api.getPokemonList(offset = offset)
            val list = response.results.map {
                PokemonDomainModel(
                    name = it.name.replaceFirstChar { c ->
                        if (c.isLowerCase()) c.titlecase(Locale.getDefault()) else c.toString()
                    }
                )
            }
            cachePokemonList(list)
            list
        } catch (_: Exception) {
            getPokemonListFromLocal(offset, limit = 10)
        }
    }

    override suspend fun getPokemonDetail(name: String): PokemonDetailDomainModel {
        val local = getPokemonDetailFromLocal(name)
        if (local != null) return local

        val response = api.getPokemonDetail(name.lowercase(Locale.getDefault()))
        val abilities = response.abilities.map { it.ability.name }

        val detail = PokemonDetailDomainModel(
            name = response.name.replaceFirstChar { c ->
                if (c.isLowerCase()) c.titlecase(Locale.getDefault()) else c.toString()
            },
            abilities = abilities
        )

        cachePokemonDetail(detail)

        return detail
    }

    override suspend fun searchPokemon(name: String): PokemonDetailDomainModel {
        return getPokemonDetail(name)
    }




    private fun cachePokemonList(list: List<PokemonDomainModel>) {
        db.inBatch(UnitOfWork {
            list.forEach { pokemon ->
                val id = "pokemon::${pokemon.name.lowercase(Locale.getDefault())}"
                val existing = db.getDocument(id)
                val doc = if (existing != null) {
                    existing.toMutable()
                } else {
                    MutableDocument(id)
                        .setString("type", "pokemon")
                }

                doc.setString("name", pokemon.name)
                db.save(doc)
            }

        })
    }

    private fun cachePokemonDetail(detail: PokemonDetailDomainModel) {
        val id = "pokemon::${detail.name.lowercase(Locale.getDefault())}"
        val existing = db.getDocument(id)
        val doc = if (existing != null) {
            existing.toMutable()
        } else {
            MutableDocument(id)
                .setString("type", "pokemon")
        }

        val abilitiesArray = MutableArray()
        detail.abilities.forEach { abilitiesArray.addString(it) }

        doc.setString("name", detail.name)
        doc.setArray("abilities", abilitiesArray)

        db.save(doc)
    }

    private fun getPokemonListFromLocal(offset: Int, limit: Int): List<PokemonDomainModel> {
        val query = QueryBuilder
            .select(
                SelectResult.property("name")
            )
            .from(DataSource.database(db))
            .where(Expression.property("type").equalTo(Expression.string("pokemon")))
            .orderBy(Ordering.property("name"))
            .limit(Expression.intValue(limit), Expression.intValue(offset))

        val result = query.execute()

        return result.mapNotNull { row ->
            val name = row.getString("name") ?: return@mapNotNull null
            PokemonDomainModel(name = name)
        }
    }

    private fun getPokemonDetailFromLocal(name: String): PokemonDetailDomainModel? {
        val id = "pokemon::${name.lowercase(Locale.getDefault())}"
        val doc = db.getDocument(id) ?: return null

        val storedName = doc.getString("name") ?: return null

        val abilitiesArray = doc.getArray("abilities") ?: return null

        val abilities = abilitiesArray.toList().mapNotNull {
            it as? String
        }

        return PokemonDetailDomainModel(
            name = storedName,
            abilities = abilities
        )
    }

    private fun hashPassword(password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

