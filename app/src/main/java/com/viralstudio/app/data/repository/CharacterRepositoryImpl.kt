package com.viralstudio.app.data.repository

import com.viralstudio.app.data.local.CharacterDao
import com.viralstudio.app.data.local.CharacterEntity
import com.viralstudio.app.domain.model.CharacterProfile
import com.viralstudio.app.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CharacterRepositoryImpl(private val dao: CharacterDao) : CharacterRepository {
    override fun observeCharacters(): Flow<List<CharacterProfile>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveCharacter(character: CharacterProfile): Long =
        dao.insert(character.toEntity())

    override suspend fun toggleLock(characterId: Long, locked: Boolean) =
        dao.updateLock(characterId, locked)

    override suspend fun deleteCharacter(characterId: Long) =
        dao.deleteById(characterId)

    override suspend fun seedSamplesIfEmpty() {
        if (dao.count() == 0) {
            dao.insert(
                CharacterEntity(
                    name = "Rohan",
                    role = "Older Brother",
                    artStyle = "3D Cartoon Animation",
                    faceTraits = "Warm brown eyes, light stubble, friendly oval face",
                    hairstyle = "Short neat black wavy hair",
                    clothing = "Royal blue hoodie with white collar stripe, dark jeans",
                    accessories = "Silver wristwatch on left wrist",
                    referenceImagePath = "",
                    seedNumber = 482910L,
                    isLocked = true,
                    isSample = true,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            dao.insert(
                CharacterEntity(
                    name = "Ananya",
                    role = "Younger Sister",
                    artStyle = "3D Cartoon Animation",
                    faceTraits = "Big expressive dark eyes, bright smile, rosy cheeks",
                    hairstyle = "Two braided ponytails with purple ribbons",
                    clothing = "Pastel yellow kurta with cyan dupatta",
                    accessories = "Small beaded bracelet",
                    referenceImagePath = "",
                    seedNumber = 739104L,
                    isLocked = true,
                    isSample = true,
                    createdAtMillis = System.currentTimeMillis() - 1000
                )
            )
        }
    }

    private fun CharacterEntity.toDomain() = CharacterProfile(
        id = id,
        name = name,
        role = role,
        artStyle = artStyle,
        faceTraits = faceTraits,
        hairstyle = hairstyle,
        clothing = clothing,
        accessories = accessories,
        referenceImagePath = referenceImagePath,
        seedNumber = seedNumber,
        isLocked = isLocked,
        isSample = isSample,
        createdAtMillis = createdAtMillis
    )

    private fun CharacterProfile.toEntity() = CharacterEntity(
        id = id,
        name = name,
        role = role,
        artStyle = artStyle,
        faceTraits = faceTraits,
        hairstyle = hairstyle,
        clothing = clothing,
        accessories = accessories,
        referenceImagePath = referenceImagePath,
        seedNumber = seedNumber,
        isLocked = isLocked,
        isSample = isSample,
        createdAtMillis = createdAtMillis
    )
}
