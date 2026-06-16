package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        PostEntity::class,
        GroupEntity::class,
        EventEntity::class,
        BusinessEntity::class,
        MarketplaceItem::class,
        PassportBadge::class,
        LocalNewsItem::class,
        AssistantMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun peachtreeDao(): PeachtreeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "peachtree_database"
                )
                .addCallback(PeachtreeDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class PeachtreeDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDb(database.peachtreeDao())
                }
            }
        }

        suspend fun populateDb(dao: PeachtreeDao) {
            // --- Default Current User ---
            dao.insertUser(User(id = 1, username = "AtlantaLocal", isVerified = true, residentSince = "2020", trustScore = 98))

            // --- Groups Seed ---
            dao.insertGroup(GroupEntity("Atlanta Falcons Fans", "Rise Up! Discussion and updates for all Falcons fans.", "Sports", 4820, true, "sports_football"))
            dao.insertGroup(GroupEntity("Midtown Residents", "A group for Midtown residents to share advice, news, and safety alerts.", "Neighborhood", 1240, true, "location_city"))
            dao.insertGroup(GroupEntity("Georgia Tech Alumni", "Connecting GT alumni in Atlanta for networking and events.", "Alumni", 3590, false, "school"))
            dao.insertGroup(GroupEntity("Atlanta Cyclists", "Weekly ride meetups, beltline updates, and cycling route tips.", "Hobby", 940, false, "directions_bike"))
            dao.insertGroup(GroupEntity("Atlanta Foodies", "The ultimate guide to Atlanta restaurants, street markets, and popup events.", "Hobby", 8430, true, "restaurant"))
            dao.insertGroup(GroupEntity("Old Fourth Ward Association", "O4W neighborhood organizing, civic planning, and parks cleanup.", "Neighborhood", 650, false, "diversity_3"))

            // --- Local Discussions / Channels & Feed Posts Seed ---
            dao.insertPost(PostEntity(
                authorName = "Mayor Andre Dickens",
                authorRole = "City Official",
                isAuthorVerified = true,
                text = "Exciting progress for the city! Today we broke ground on a new MARTA expansion transit corridor and 2 miles of active Beltline paved path in the Southside. Together, we are building a more accessible, connected Atlanta.",
                neighborhood = "Downtown",
                channel = "City Hall",
                likes = 245,
                commentsCount = 38
            ))

            dao.insertPost(PostEntity(
                authorName = "Sarah Jenkins",
                authorRole = "Resident",
                text = "Avoid I-75 North near Howell Mill Rd if you can. A tree fell across two lanes blocking traffic, causing severe gridlock. Commute times are backed up 45 minutes. Take Northside Drive instead!",
                neighborhood = "Midtown",
                channel = "Traffic & Transit",
                likes = 82,
                commentsCount = 14
            ))

            dao.insertPost(PostEntity(
                authorName = "Atlanta United",
                authorRole = "Verified Team",
                isAuthorVerified = true,
                text = "MATCH DAY! 🔴⚫️ We host New York at Mercedes-Benz Stadium. Kickoff at 7:30 PM. Let's make some noise! Who is heading to the gulch for the tailgate?",
                neighborhood = "Downtown",
                channel = "Sports",
                likes = 512,
                commentsCount = 76
            ))

            dao.insertPost(PostEntity(
                authorName = "Marcus Thompson",
                authorRole = "Food Blogger",
                text = "Huge recommendation for Lazy Betty in Midtown: their new summer tasting menu is incredible! Every dish tells a story. The Georgia Peach and caviar starter is a work of art. 🍑✨ Perfect spot for celebration.",
                neighborhood = "Midtown",
                channel = "Food & Drink",
                likes = 120,
                commentsCount = 22
            ))

            dao.insertPost(PostEntity(
                authorName = "TechSquare Venture",
                authorRole = "Business Owner",
                text = "We have 3 openings for Mid-Level Android Engineers at our startup in Tech Square, Midtown! Full details, dynamic workspace, competitive compensation. Apply or DM me today!",
                neighborhood = "Midtown",
                channel = "Business",
                likes = 45,
                commentsCount = 8
            ))

            dao.insertPost(PostEntity(
                authorName = "Beltline Alliance",
                authorRole = "Civic Organisation",
                isAuthorVerified = true,
                text = "Poll: Which segment of the Beltline do you use most frequently on weekends? Let's compile data for community crowd control measures.",
                neighborhood = "Old Fourth Ward",
                channel = "City Hall",
                likes = 34,
                commentsCount = 128,
                pollQuestion = "Which Beltline Segment is your favorite?",
                pollOptions = "Eastside Trail,Westside Trail,Northside Trail,Southside Trail",
                pollVotes = "312,118,54,92"
            ))

            // --- Events Seed ---
            dao.insertEvent(EventEntity(
                title = "Atlanta Peachtree Road Race",
                description = "The world's largest 10K running event returns! Join 60,000 runners starting in Buckhead and ending in Piedmont Park on July 4th.",
                date = "Jul 4, 2026",
                time = "7:00 AM",
                location = "Peachtree Rd (Buckhead to Midtown)",
                neighborhood = "Buckhead",
                isRSVPed = true,
                ticketsPrice = 0.0,
                organizer = "Atlanta Track Club",
                attendeesCount = 15201
            ))

            dao.insertEvent(EventEntity(
                title = "Virginia-Highland Summerfest",
                description = "Annual festival celebrating fine art, live blues and indie music, local food, and a 5K community run in historic VaHi neighborhood.",
                date = "Jun 20, 2026",
                time = "10:00 AM",
                location = "Virginia Ave & N. Highland Ave",
                neighborhood = "Virginia-Highland",
                isRSVPed = false,
                ticketsPrice = 0.0,
                organizer = "VaHi Community Association",
                attendeesCount = 354
            ))

            dao.insertEvent(EventEntity(
                title = "Atlanta United vs Orlando City",
                description = "Major MLS Southern Derby at Mercedes-Benz Stadium. Join the supporter tailgates and support the Five Stripes!",
                date = "Jun 21, 2026",
                time = "7:30 PM",
                location = "Mercedes-Benz Stadium",
                neighborhood = "Downtown",
                isRSVPed = false,
                ticketsPrice = 35.00,
                organizer = "Atlanta United FC",
                attendeesCount = 42500
            ))

            dao.insertEvent(EventEntity(
                title = "Piedmont Park Green Market",
                description = "Weekly farmers market hosting local organic growers, cheese makers, bakeries, artisans, live acoustic music, and coffee bars.",
                date = "Jun Saturday",
                time = "9:00 AM",
                location = "Piedmont Park Active Oval",
                neighborhood = "Midtown",
                isRSVPed = true,
                ticketsPrice = 0.0,
                organizer = "Piedmont Park Conservancy",
                attendeesCount = 450
            ))

            // --- Businesses Seed ---
            dao.insertBusiness(BusinessEntity(
                name = "Flying Biscuit Cafe",
                category = "Breakfast / Cafe",
                description = "Iconic Southern cafe serving up famous fluffy biscuits, creamy grits, and eclectic breakfast menu since 1993.",
                neighborhood = "Midtown",
                hours = "7:00 AM - 3:00 PM Daily",
                rating = 4.7f,
                reviewCount = 1420,
                promoText = "Show Peachtree app for 10% off our Signature Biscuit and Gravy Combo this Tuesday!",
                phone = "(404) 874-8887",
                address = "1001 Piedmont Ave NE, Atlanta, GA 30309",
                menuItems = "Famous Flying Biscuit, Creamy Dreamy Grits, Peach French Toast"
            ))

            dao.insertBusiness(BusinessEntity(
                name = "Ponce City Market",
                category = "Retail / Food Hall",
                description = "A massive mixed-use development located in the historic Sears building in Atlanta's Old Fourth Ward. Food court, shops, and rooftop games.",
                neighborhood = "Old Fourth Ward",
                hours = "10:00 AM - 9:00 PM Daily",
                rating = 4.8f,
                reviewCount = 5620,
                promoText = "Rooftop Peachtree Social Meetup starting at 6 PM on Friday!",
                phone = "(412) Ponce-CM",
                address = "675 Ponce De Leon Ave NE, Atlanta, GA 30308",
                menuItems = "H&F Burger, Hop's Chicken, Batter Cookie Shop"
            ))

            dao.insertBusiness(BusinessEntity(
                name = "Brick Store Pub",
                category = "Bar / Gastropub",
                description = "Cozy Decatur square staple internationally acclaimed for its extensive cellared Belgian beer selection and great pub food.",
                neighborhood = "Decatur",
                hours = "12:00 PM - Midnight",
                rating = 4.9f,
                reviewCount = 1845,
                promoText = "Local Sour Ale Tasting special tonight!",
                phone = "(404) 377-7440",
                address = "125 E Court Sq, Decatur, GA 30030",
                menuItems = "Belgian Frites, Brick Store Pub Burger, Soft Pretzels"
            ))

            // --- Marketplace Seed ---
            dao.insertMarketplaceItem(MarketplaceItem(
                title = "Retro Raleigh Road Bicycle",
                description = "10-speed Vintage Raleigh racer, light tires, Brooks leather saddle. Maintained beautifully. Perfect for riding the Atlanta Beltline!",
                price = 180.00,
                category = "Vehicles",
                neighborhood = "Inman Park",
                contact = "raleigh-beltline@webmail.com",
                sellerName = "Daniel Craig"
            ))

            dao.insertMarketplaceItem(MarketplaceItem(
                title = "Mid-Century Modern Sofa",
                description = "Beautiful custom peach-orange velvet sofa with walnut frame. Minor cat scratching on the side, otherwise pristine condition.",
                price = 450.00,
                category = "Furniture",
                neighborhood = "Buckhead",
                contact = "sofa-peach@webmail.com",
                sellerName = "Chloe Bennett"
            ))

            dao.insertMarketplaceItem(MarketplaceItem(
                title = "Peachtree Neighborhood Yard Sale!",
                description = "Moving sale this Saturday. Selling vinyl records, books, Atlanta sports vintage shirts, camera gear, and kitchen electronics.",
                price = 5.00,
                category = "Classifieds",
                neighborhood = "Grant Park",
                contact = "grantparkyardsale@webmail.com",
                sellerName = "Robert Downey"
            ))

            // --- Passport Badges Seed ---
            dao.insertBadge(PassportBadge(name = "Peachtree Explorer", description = "Visit and browse community feeds of 5 different Atlanta neighborhoods.", neighborhood = "All Atlanta", category = "Explorer", maxProgress = 5, progress = 3))
            dao.insertBadge(PassportBadge(name = "Beltline Local", description = "Create 3 posts in Old Fourth Ward, Piedmont Park or Inman Park.", neighborhood = "Old Fourth Ward", category = "Community", maxProgress = 3, progress = 1))
            dao.insertBadge(PassportBadge(name = "Peachtree Road Racer", description = "RSVP to the Atlanta Peachtree Road Race on July 4th.", neighborhood = "Buckhead", category = "Event Guy", maxProgress = 1, progress = 1, isEarned = true, dateEarned = System.currentTimeMillis() - 86400000))
            dao.insertBadge(PassportBadge(name = "Local Supporter", description = "View 3 restaurant business promotions on the Business Network.", neighborhood = "Midtown", category = "Local Supporting", maxProgress = 3, progress = 3, isEarned = true, dateEarned = System.currentTimeMillis() - 43200000))

            // --- CityWire News / Journals Seed ---
            dao.insertNewsArticle(LocalNewsItem(
                title = "Atlanta Election Phase: Meet Candidates Driving Public City Improvements",
                body = "This upcoming season, city infrastructure development, transit accessibility, and community affordable housing dominate debates. With elections approaching, we investigate the candidates' concrete plans, public record votes, and civic platform statements. Key highlights focus on expanding MARTA rail corridors versus adding express lanes on I-75.",
                category = "Election Information",
                neighborhood = "Downtown",
                isBreaking = true
            ))

            dao.insertNewsArticle(LocalNewsItem(
                title = "Atlanta Canopy Project: Preserving the City in a Forest Design Expansion",
                body = "Known internationally as the 'city in a forest', Atlanta is experiencing rapid developments that threaten its historic oak canopy. A new public safety notice from the Parks Council detailed efforts to protect Piedmont Park and Midtown trees. Activists are aiming to pass neighborhood preservation bills, requiring developers to replace any chopped down foliage with young peach and oak trees.",
                category = "Investigations",
                neighborhood = "Midtown",
                isBreaking = false
            ))

            // --- AI Assistant Conversation Seed ---
            dao.insertChatMessage(AssistantMessage(isUser = false, text = "Welcome to Peachtree, your digital Atlanta town square! I am your AI City Assistant. Ask me anything about events, businesses, traffic, neighborhood updates, or recommendations! Try typing: 'Three major festivals are happening this weekend.'"))
        }
    }
}
