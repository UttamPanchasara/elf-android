package `in`.yoursoft.square.data

import `in`.yoursoft.square.data.remote.dto.OwnerDto
import `in`.yoursoft.square.data.remote.dto.RepoDto
import `in`.yoursoft.square.data.remote.dto.toDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class RepoMapperTest {

    @Test
    fun `maps all fields from dto to domain`() {
        val dto = RepoDto(
            id = 42L,
            name = "retrofit",
            fullName = "square/retrofit",
            description = "A type-safe HTTP client",
            stars = 100,
            forks = 10,
            openIssues = 5,
            language = "Kotlin",
            owner = OwnerDto(login = "square", avatarUrl = "https://avatars.example/sq.png"),
            htmlUrl = "https://github.com/square/retrofit",
            isFork = false,
        )

        val domain = dto.toDomain()

        assertEquals(42L, domain.id)
        assertEquals("retrofit", domain.name)
        assertEquals("square/retrofit", domain.fullName)
        assertEquals("A type-safe HTTP client", domain.description)
        assertEquals(100, domain.stars)
        assertEquals(10, domain.forks)
        assertEquals(5, domain.openIssues)
        assertEquals("Kotlin", domain.language)
        assertEquals("https://avatars.example/sq.png", domain.ownerAvatarUrl)
        assertEquals("https://github.com/square/retrofit", domain.htmlUrl)
        assertFalse(domain.isFork)
    }

    @Test
    fun `null description and language are preserved`() {
        val dto = RepoDto(
            id = 1L,
            name = "x",
            fullName = "square/x",
            description = null,
            stars = 0,
            forks = 0,
            openIssues = 0,
            language = null,
            owner = OwnerDto(login = "square", avatarUrl = ""),
            htmlUrl = "",
            isFork = false,
        )

        val domain = dto.toDomain()

        assertNull(domain.description)
        assertNull(domain.language)
    }
}
