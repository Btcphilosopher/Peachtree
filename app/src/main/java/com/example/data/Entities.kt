package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 1,
    val username: String,
    val isVerified: Boolean = false,
    val isBusiness: Boolean = false,
    val residentSince: String = "2024",
    val trustScore: Int = 95
) : Serializable

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorRole: String = "Resident", // Resident, Business Owner, Civic Leader, Journalist
    val isAuthorVerified: Boolean = false,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val neighborhood: String, // Midtown, Buckhead, Virginia-Highland, Decatur, etc.
    val channel: String? = null, // City Hall, Traffic & Transit, Sports, Food & Drink, Business
    val groupName: String? = null, // Falcons Fans, Cyclists, etc.
    val isLiked: Boolean = false,
    val imageUrl: String? = null,
    val isNews: Boolean = false,
    val pollQuestion: String? = null,
    val pollOptions: String? = null, // JSON/comma separated options: "Yes,No"
    val pollVotes: String? = null // Comma separated counts: "12,4"
) : Serializable

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val name: String,
    val description: String,
    val category: String, // Neighborhood, Sports, Alumni, Hobby, Business
    val membersCount: Int = 1,
    val joined: Boolean = false,
    val iconName: String
) : Serializable

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val neighborhood: String,
    val isRSVPed: Boolean = false,
    val ticketsPrice: Double = 0.0,
    val organizer: String,
    val attendeesCount: Int = 12
) : Serializable

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // Restaurant, Cafe, Bar, Service, Retail
    val description: String,
    val neighborhood: String,
    val hours: String,
    val rating: Float = 4.5f,
    val reviewCount: Int = 12,
    val promoText: String? = null,
    val phone: String,
    val address: String,
    val menuItems: String? = null // Comma separated highlights
) : Serializable

@Entity(tableName = "marketplace")
data class MarketplaceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val price: Double,
    val category: String, // Vehicles, Furniture, Electronics, Jobs, Property, Services
    val neighborhood: String,
    val contact: String,
    val sellerName: String,
    val isSold: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "passport_badges")
data class PassportBadge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val neighborhood: String,
    val category: String, // Explorer, Community, Event Guy, Local Supporting
    val isEarned: Boolean = false,
    val progress: Int = 0,
    val maxProgress: Int = 1,
    val dateEarned: Long? = null
) : Serializable

@Entity(tableName = "news")
data class LocalNewsItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val source: String = "CityWire",
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String, // Investigations, Public Notices, Civic Updates, General News
    val readTimeMinutes: Int = 3,
    val isBreaking: Boolean = false,
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val neighborhood: String
) : Serializable

@Entity(tableName = "assistant_messages")
data class AssistantMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
