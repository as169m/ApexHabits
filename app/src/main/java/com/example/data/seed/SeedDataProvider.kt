package com.example.data.seed

import com.example.data.local.entities.*

object SeedDataProvider {

    val defaultCategories: List<HabitCategoryEntity> = listOf(
        HabitCategoryEntity(name = "Health", icon = "heart", color = "#22C55E", sortOrder = 0),
        HabitCategoryEntity(name = "Fitness", icon = "fitness", color = "#EF4444", sortOrder = 1),
        HabitCategoryEntity(name = "Productivity", icon = "bolt", color = "#2563EB", sortOrder = 2),
        HabitCategoryEntity(name = "Personal Development", icon = "sparkle", color = "#7C3AED", sortOrder = 3),
        HabitCategoryEntity(name = "Mental Health", icon = "brain", color = "#06B6D4", sortOrder = 4),
        HabitCategoryEntity(name = "Financial Discipline", icon = "money", color = "#F59E0B", sortOrder = 5),
        HabitCategoryEntity(name = "Career", icon = "work", color = "#6366F1", sortOrder = 6),
        HabitCategoryEntity(name = "Business", icon = "business", color = "#0EA5E9", sortOrder = 7),
        HabitCategoryEntity(name = "Learning", icon = "study", color = "#A855F7", sortOrder = 8),
        HabitCategoryEntity(name = "Spirituality", icon = "leaf", color = "#14B8A6", sortOrder = 9),
        HabitCategoryEntity(name = "Family", icon = "family", color = "#EC4899", sortOrder = 10),
        HabitCategoryEntity(name = "Relationships", icon = "people", color = "#F43F5E", sortOrder = 11),
        HabitCategoryEntity(name = "Sleep", icon = "sleep", color = "#6366F1", sortOrder = 12),
        HabitCategoryEntity(name = "Nutrition", icon = "fruit", color = "#84CC16", sortOrder = 13),
        HabitCategoryEntity(name = "Digital Detox", icon = "phone_off", color = "#F97316", sortOrder = 14),
        HabitCategoryEntity(name = "Self-Care", icon = "smile", color = "#EC4899", sortOrder = 15),
        HabitCategoryEntity(name = "Creativity", icon = "brush", color = "#8B5CF6", sortOrder = 16)
    )

    val starterHabitsPreview: List<HabitTemplateEntity> by lazy {
        defaultTemplates.take(8)
    }

    val defaultTemplates: List<HabitTemplateEntity> = listOf(
        // Health (10)
        tpl("Drink 8 Glasses of Water", "Stay hydrated throughout the day.", "Health", "water", "💧", "#06B6D4", "NUMERIC", 8.0, "glasses", "ANYTIME"),
        tpl("Drink 3 Liters of Water", "Optimal daily hydration goal.", "Health", "water", "🚰", "#0EA5E9", "NUMERIC", 3.0, "liters", "ANYTIME"),
        tpl("Take Daily Vitamins", "Consistent micronutrient routine.", "Health", "pill", "💊", "#22C55E", "YES_NO", 1.0, "dose", "MORNING"),
        tpl("Morning Walk", "Get sunlight and gentle movement.", "Health", "walk", "🚶", "#10B981", "DURATION", 20.0, "minutes", "MORNING"),
        tpl("Posture Check", "Reset shoulders and spine.", "Health", "stretch", "🧘", "#14B8A6", "YES_NO", 1.0, "times", "AFTERNOON"),
        tpl("Get Morning Sunlight", "10 minutes of natural daylight.", "Health", "wake", "☀️", "#F59E0B", "DURATION", 10.0, "minutes", "EARLY_MORNING"),
        tpl("Wash Face Twice", "Morning and evening skincare.", "Health", "water", "🫧", "#06B6D4", "NUMERIC", 2.0, "times", "ANYTIME"),
        tpl("Floss Teeth", "Daily dental hygiene habit.", "Health", "smile", "😁", "#22C55E", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("No Smoking Today", "Track smoke-free days and savings.", "Health", "no_smoking", "🚭", "#EF4444", "QUIT", 1.0, "day", "ANYTIME"),
        tpl("20-20-20 Eye Break", "Rest eyes from screens regularly.", "Health", "heart", "👀", "#14B8A6", "NUMERIC", 5.0, "breaks", "AFTERNOON"),

        // Fitness (10)
        tpl("Exercise 30 Minutes", "Cardio, strength, or mobility.", "Fitness", "fitness", "🏋️", "#EF4444", "DURATION", 30.0, "minutes", "MORNING"),
        tpl("Walk 10,000 Steps", "Daily active step milestone.", "Fitness", "walk", "👟", "#22C55E", "NUMERIC", 10000.0, "steps", "ANYTIME"),
        tpl("Complete 50 Push-Ups", "Build upper-body endurance.", "Fitness", "bolt", "💪", "#F97316", "NUMERIC", 50.0, "reps", "MORNING"),
        tpl("Run 5 Kilometers", "Outdoor or treadmill cardio run.", "Fitness", "run", "🏃", "#EF4444", "NUMERIC", 5.0, "km", "MORNING"),
        tpl("Stretch for 10 Minutes", "Improve flexibility and recovery.", "Fitness", "stretch", "🤸", "#10B981", "DURATION", 10.0, "minutes", "EVENING"),
        tpl("Core Plank Hold", "Strengthen abs and lower back.", "Fitness", "timer", "⏱️", "#F59E0B", "DURATION", 3.0, "minutes", "MORNING"),
        tpl("100 Squats Challenge", "Daily lower-body strength.", "Fitness", "fitness", "🦵", "#E11D48", "NUMERIC", 100.0, "reps", "ANYTIME"),
        tpl("Cycle 20 Minutes", "Low-impact endurance workout.", "Fitness", "bike", "🚴", "#06B6D4", "DURATION", 20.0, "minutes", "EVENING"),
        tpl("Take the Stairs", "Extra movement during the day.", "Fitness", "walk", "🪜", "#84CC16", "YES_NO", 1.0, "time", "AFTERNOON"),
        tpl("Track Workout Log", "Record sets, reps, and weights.", "Fitness", "journal", "📋", "#6366F1", "YES_NO", 1.0, "time", "EVENING"),

        // Productivity (10)
        tpl("Plan Tomorrow", "Write top tasks before bed.", "Productivity", "calendar", "🗓️", "#2563EB", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("Complete 3 Important Tasks", "Execute your highest-impact MITs.", "Productivity", "target", "🎯", "#2563EB", "NUMERIC", 3.0, "tasks", "ANYTIME"),
        tpl("Deep Work 90 Minutes", "Distraction-free focus block.", "Productivity", "timer", "🧠", "#7C3AED", "DURATION", 90.0, "minutes", "MORNING"),
        tpl("Clean Workspace", "Clear desk for sharp thinking.", "Productivity", "clean", "🧹", "#0EA5E9", "YES_NO", 1.0, "time", "EVENING"),
        tpl("Inbox Zero", "Process emails and messages once.", "Productivity", "check", "📧", "#2563EB", "YES_NO", 1.0, "time", "AFTERNOON"),
        tpl("Make Bed", "Immediate morning momentum win.", "Productivity", "wake", "🛏️", "#10B981", "YES_NO", 1.0, "time", "EARLY_MORNING"),
        tpl("Wake Up Early", "Start the day before the rush.", "Productivity", "wake", "⏰", "#F59E0B", "YES_NO", 1.0, "time", "EARLY_MORNING"),
        tpl("Time-Block Day", "Assign hours to priorities.", "Productivity", "calendar", "📅", "#6366F1", "YES_NO", 1.0, "time", "MORNING"),
        tpl("Weekly Review", "Reflect on wins and adjust plans.", "Productivity", "journal", "📊", "#7C3AED", "YES_NO", 1.0, "time", "EVENING"),
        tpl("Zero Multitasking Block", "Single-task for 45 minutes.", "Productivity", "bolt", "⚡", "#2563EB", "DURATION", 45.0, "minutes", "AFTERNOON"),

        // Learning (9)
        tpl("Read 20 Pages", "Consistent daily reading habit.", "Learning", "read", "📚", "#A855F7", "NUMERIC", 20.0, "pages", "NIGHT"),
        tpl("Read 10 Pages", "Easy starting reading target.", "Learning", "book", "📖", "#8B5CF6", "NUMERIC", 10.0, "pages", "EVENING"),
        tpl("Practice Coding 60 Minutes", "Build projects or solve problems.", "Learning", "code", "💻", "#2563EB", "DURATION", 60.0, "minutes", "EVENING"),
        tpl("Learn New Vocabulary", "Master 5 new words daily.", "Learning", "language", "🗣️", "#06B6D4", "NUMERIC", 5.0, "words", "MORNING"),
        tpl("Study 2 Hours", "Focused academic or course study.", "Learning", "study", "🎓", "#6366F1", "DURATION", 120.0, "minutes", "AFTERNOON"),
        tpl("Solve 1 Algorithm Problem", "Sharpen analytical thinking.", "Learning", "brain", "🧩", "#7C3AED", "YES_NO", 1.0, "problem", "EVENING"),
        tpl("Listen to Educational Podcast", "Learn during commute or walk.", "Learning", "music", "🎧", "#0EA5E9", "DURATION", 20.0, "minutes", "AFTERNOON"),
        tpl("Read Technical Docs", "Deepen mastery of your craft.", "Learning", "laptop", "📘", "#2563EB", "DURATION", 30.0, "minutes", "ANYTIME"),
        tpl("Practice Typing Speed", "10 minutes of touch typing.", "Learning", "laptop", "⌨️", "#14B8A6", "DURATION", 10.0, "minutes", "ANYTIME"),

        // Financial Discipline (8)
        tpl("Track Daily Expenses", "Log every purchase for awareness.", "Financial Discipline", "wallet", "🧾", "#F59E0B", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("Save ₹100 Daily", "Small automated wealth habit.", "Financial Discipline", "money", "💰", "#22C55E", "NUMERIC", 100.0, "₹", "ANYTIME"),
        tpl("Avoid Unnecessary Purchases", "Pause before impulse spending.", "Financial Discipline", "shield", "🛑", "#EF4444", "QUIT", 1.0, "day", "ANYTIME"),
        tpl("Spending Cap ₹200", "Keep discretionary spend in check.", "Financial Discipline", "wallet", "💳", "#F59E0B", "LIMIT", 200.0, "₹", "NIGHT"),
        tpl("Review Financial Goals", "Check budget and savings rate.", "Financial Discipline", "target", "📈", "#10B981", "YES_NO", 1.0, "time", "EVENING"),
        tpl("Pack Homemade Lunch", "Save money and eat healthier.", "Financial Discipline", "food", "🍱", "#84CC16", "YES_NO", 1.0, "time", "MORNING"),
        tpl("Read Finance Article", "Grow financial literacy daily.", "Financial Discipline", "read", "📰", "#F59E0B", "YES_NO", 1.0, "article", "ANYTIME"),
        tpl("Zero Food Delivery", "Avoid ordering takeout today.", "Financial Discipline", "food", "🍳", "#F97316", "QUIT", 1.0, "day", "ANYTIME"),

        // Business & Career (8)
        tpl("Contact Potential Client", "Consistent outbound pipeline.", "Business", "business", "📞", "#0EA5E9", "NUMERIC", 2.0, "clients", "MORNING"),
        tpl("Follow Up With Clients", "Nurture warm leads and quotes.", "Business", "people", "🤝", "#2563EB", "YES_NO", 1.0, "time", "AFTERNOON"),
        tpl("Publish Content", "Share useful insights publicly.", "Business", "sparkle", "📣", "#7C3AED", "YES_NO", 1.0, "post", "AFTERNOON"),
        tpl("Work on Side Project", "Invest 60 min in your asset.", "Business", "laptop", "🚀", "#6366F1", "DURATION", 60.0, "minutes", "EVENING"),
        tpl("Network With 1 Peer", "Send a thoughtful message.", "Career", "people", "🌐", "#0EA5E9", "YES_NO", 1.0, "person", "AFTERNOON"),
        tpl("Document Work Wins", "Track impact for reviews.", "Career", "journal", "🏅", "#F59E0B", "YES_NO", 1.0, "time", "EVENING"),
        tpl("Practice Public Speaking", "Rehearse clarity for 10 min.", "Career", "music", "🎤", "#EC4899", "DURATION", 10.0, "minutes", "MORNING"),
        tpl("Learn Industry Trend", "Stay ahead in your career.", "Career", "brain", "💡", "#6366F1", "YES_NO", 1.0, "time", "MORNING"),

        // Mental Health & Personal Development (10)
        tpl("Meditate 15 Minutes", "Quiet the mind and breathe.", "Mental Health", "meditate", "🧘", "#06B6D4", "DURATION", 15.0, "minutes", "MORNING"),
        tpl("Practice Gratitude", "Write 3 things you appreciate.", "Personal Development", "heart", "🙏", "#EC4899", "NUMERIC", 3.0, "items", "NIGHT"),
        tpl("Write Daily Journal", "Clear thoughts onto paper.", "Personal Development", "journal", "✍️", "#7C3AED", "YES_NO", 1.0, "entry", "NIGHT"),
        tpl("Read Affirmations", "Prime your mindset for action.", "Personal Development", "sparkle", "✨", "#A855F7", "YES_NO", 1.0, "time", "EARLY_MORNING"),
        tpl("Review Personal Goals", "Stay aligned with what matters.", "Personal Development", "target", "🎯", "#2563EB", "YES_NO", 1.0, "time", "MORNING"),
        tpl("Box Breathing", "Calm nervous system in 5 min.", "Mental Health", "leaf", "🌬️", "#14B8A6", "DURATION", 5.0, "minutes", "ANYTIME"),
        tpl("No Complaining", "Shift toward solution mindset.", "Personal Development", "smile", "🌈", "#22C55E", "QUIT", 1.0, "day", "ANYTIME"),
        tpl("Evening Check-In", "Note mood, energy, and lessons.", "Mental Health", "brain", "💭", "#06B6D4", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("Spend Time Outdoors", "Unplug and recharge in nature.", "Mental Health", "leaf", "🌳", "#22C55E", "DURATION", 20.0, "minutes", "AFTERNOON"),
        tpl("1 Minute Silence", "Pause between demanding tasks.", "Mental Health", "meditate", "🕯️", "#6366F1", "DURATION", 1.0, "minutes", "ANYTIME"),

        // Sleep (6)
        tpl("Sleep On Time", "In bed at target bedtime.", "Sleep", "sleep", "😴", "#6366F1", "YES_NO", 1.0, "night", "NIGHT"),
        tpl("Sleep 8 Hours", "Full restorative sleep cycle.", "Sleep", "sleep", "🛌", "#8B5CF6", "NUMERIC", 8.0, "hours", "NIGHT"),
        tpl("No Caffeine After 2 PM", "Protect deep sleep quality.", "Sleep", "coffee", "☕", "#F59E0B", "LIMIT", 2.0, "cups", "AFTERNOON"),
        tpl("Dim Lights Before Bed", "Trigger natural melatonin.", "Sleep", "sleep", "🌆", "#6366F1", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("Read Instead of Scroll", "Screen-free wind-down routine.", "Sleep", "book", "🌙", "#7C3AED", "DURATION", 15.0, "minutes", "NIGHT"),
        tpl("Cool Quiet Bedroom", "Prep environment for rest.", "Sleep", "clean", "❄️", "#0EA5E9", "YES_NO", 1.0, "time", "NIGHT"),

        // Nutrition (8)
        tpl("Eat Fresh Fruit", "Natural vitamins and fiber.", "Nutrition", "fruit", "🍎", "#84CC16", "NUMERIC", 2.0, "servings", "ANYTIME"),
        tpl("No Junk Food", "Fuel your body with real food.", "Nutrition", "food", "🥗", "#22C55E", "QUIT", 1.0, "day", "ANYTIME"),
        tpl("No Added Sugar", "Steady energy without crashes.", "Nutrition", "shield", "🚫", "#EF4444", "QUIT", 1.0, "day", "ANYTIME"),
        tpl("Eat Vegetables at Dinner", "Nutrient-rich evening meal.", "Nutrition", "fruit", "🥦", "#22C55E", "YES_NO", 1.0, "meal", "EVENING"),
        tpl("Hit Protein Target", "Support strength and satiety.", "Nutrition", "food", "🥚", "#F59E0B", "NUMERIC", 100.0, "g", "ANYTIME"),
        tpl("High-Protein Breakfast", "Energized start to the morning.", "Nutrition", "food", "🥣", "#84CC16", "YES_NO", 1.0, "meal", "MORNING"),
        tpl("Limit Coffee to 2 Cups", "Balanced energy intake.", "Nutrition", "coffee", "☕", "#F97316", "LIMIT", 2.0, "cups", "ANYTIME"),
        tpl("Mindful Eating", "No screens while eating meals.", "Nutrition", "smile", "🍽️", "#10B981", "YES_NO", 1.0, "meal", "AFTERNOON"),

        // Digital Detox (7)
        tpl("No Late-Night Scrolling", "Keep phone away after 10 PM.", "Digital Detox", "phone_off", "📵", "#F97316", "QUIT", 1.0, "night", "NIGHT"),
        tpl("Social Media Cap 60m", "Stay intentional online.", "Digital Detox", "phone_off", "⏳", "#EF4444", "LIMIT", 60.0, "minutes", "ANYTIME"),
        tpl("No Social Media", "Full digital clarity day.", "Digital Detox", "shield", "🧘", "#F97316", "QUIT", 1.0, "day", "ANYTIME"),
        tpl("Phone-Free First Hour", "Start morning without feeds.", "Digital Detox", "wake", "🌄", "#F59E0B", "YES_NO", 1.0, "morning", "EARLY_MORNING"),
        tpl("Leave Phone Outside Room", "Better focus and deep sleep.", "Digital Detox", "sleep", "🔌", "#6366F1", "YES_NO", 1.0, "night", "NIGHT"),
        tpl("Mute Non-Essential Alerts", "Protect deep attention.", "Digital Detox", "phone_off", "🔕", "#0EA5E9", "YES_NO", 1.0, "time", "MORNING"),
        tpl("Analog Evening Hour", "One hour completely offline.", "Digital Detox", "book", "📻", "#14B8A6", "DURATION", 60.0, "minutes", "EVENING"),

        // Self-Care & Spirituality (8)
        tpl("Prayer or Reflection", "Center yourself spiritually.", "Spirituality", "leaf", "🕊️", "#14B8A6", "DURATION", 10.0, "minutes", "EARLY_MORNING"),
        tpl("Practice Kindness", "Do one thoughtful act today.", "Spirituality", "heart", "💛", "#F59E0B", "YES_NO", 1.0, "act", "ANYTIME"),
        tpl("Evening Skincare", "Cleanse and moisturize.", "Self-Care", "sparkle", "🧴", "#EC4899", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("Take a Relaxing Shower", "Decompress after a long day.", "Self-Care", "water", "🚿", "#06B6D4", "YES_NO", 1.0, "time", "EVENING"),
        tpl("15 Min Hobby Time", "Do something purely for joy.", "Self-Care", "smile", "🎈", "#A855F7", "DURATION", 15.0, "minutes", "EVENING"),
        tpl("Unplugged Tea Break", "Savor a calm warm drink.", "Self-Care", "coffee", "🍵", "#10B981", "YES_NO", 1.0, "break", "AFTERNOON"),
        tpl("Self-Compassion Check", "Speak kindly to yourself.", "Self-Care", "heart", "🫶", "#EC4899", "YES_NO", 1.0, "time", "NIGHT"),
        tpl("Digital Tidy", "Clean photos or files for 5m.", "Self-Care", "clean", "🗂️", "#6366F1", "DURATION", 5.0, "minutes", "ANYTIME"),

        // Family, Relationships & Creativity (12)
        tpl("Call Parents or Family", "Stay connected with loved ones.", "Family", "family", "📞", "#EC4899", "YES_NO", 1.0, "call", "EVENING"),
        tpl("Quality Family Time", "30 min fully present together.", "Family", "family", "🏡", "#F43F5E", "DURATION", 30.0, "minutes", "EVENING"),
        tpl("Eat Dinner Together", "Device-free shared meal.", "Family", "food", "🍲", "#EC4899", "YES_NO", 1.0, "meal", "EVENING"),
        tpl("Compliment Someone", "Express sincere appreciation.", "Relationships", "people", "💬", "#F43F5E", "YES_NO", 1.0, "time", "ANYTIME"),
        tpl("Active Listening", "Give undivided attention today.", "Relationships", "heart", "👂", "#EC4899", "YES_NO", 1.0, "time", "ANYTIME"),
        tpl("Text a Good Friend", "Nurture lasting friendships.", "Relationships", "people", "💌", "#A855F7", "YES_NO", 1.0, "message", "AFTERNOON"),
        tpl("Write 500 Words", "Daily creative or essay writing.", "Creativity", "journal", "✒️", "#8B5CF6", "NUMERIC", 500.0, "words", "MORNING"),
        tpl("Sketch or Draw", "Express ideas visually.", "Creativity", "brush", "🎨", "#EC4899", "DURATION", 20.0, "minutes", "EVENING"),
        tpl("Practice an Instrument", "Build musical skill steadily.", "Creativity", "music", "🎸", "#7C3AED", "DURATION", 25.0, "minutes", "EVENING"),
        tpl("Take 1 Creative Photo", "Train your eye to notice beauty.", "Creativity", "sparkle", "📷", "#06B6D4", "YES_NO", 1.0, "photo", "ANYTIME"),
        tpl("Brainstorm 5 Ideas", "Keep creative muscles sharp.", "Creativity", "brain", "💡", "#F59E0B", "NUMERIC", 5.0, "ideas", "MORNING"),
        tpl("No Gossip", "Keep conversations uplifting.", "Relationships", "shield", "🤐", "#10B981", "QUIT", 1.0, "day", "ANYTIME")
    )

    private fun tpl(
        name: String, desc: String, cat: String, icon: String, emoji: String,
        color: String, type: String, target: Double, unit: String, tod: String
    ) = HabitTemplateEntity(
        name = name, description = desc, categoryName = cat, icon = icon, emoji = emoji,
        color = color, habitType = type, targetValue = target, targetUnit = unit, timeOfDay = tod
    )

    val defaultChallenges: List<ChallengeEntity> = listOf(
        ChallengeEntity(title = "7-Day Productivity Challenge", description = "Plan tomorrow and complete 3 key tasks every day for a week.", durationDays = 7, dailyTargetText = "3 MITs + evening plan", color = "#2563EB", icon = "bolt", reward = "Guilt-free movie night", xpReward = 250),
        ChallengeEntity(title = "21-Day Habit Builder", description = "Lock in your foundational morning routine for 21 straight days.", durationDays = 21, dailyTargetText = "Complete core morning habit", color = "#7C3AED", icon = "flame", reward = "New book or gear", xpReward = 250),
        ChallengeEntity(title = "30-Day Fitness Challenge", description = "Move your body intentionally for at least 30 minutes daily.", durationDays = 30, dailyTargetText = "30 min workout or walk", color = "#EF4444", icon = "fitness", reward = "Fresh workout apparel", xpReward = 250),
        ChallengeEntity(title = "30-Day Reading Challenge", description = "Read 20 pages every single day to finish 2+ books this month.", durationDays = 30, dailyTargetText = "20 pages daily", color = "#A855F7", icon = "read", reward = "Buy 2 dream books", xpReward = 250),
        ChallengeEntity(title = "30-Day Digital Detox", description = "Reclaim your attention by skipping late-night scrolling.", durationDays = 30, dailyTargetText = "Phone away after 10 PM", color = "#F97316", icon = "phone_off", reward = "Weekend nature trip", xpReward = 250),
        ChallengeEntity(title = "30-Day Financial Discipline", description = "Log every expense and avoid impulse spending for a month.", durationDays = 30, dailyTargetText = "Track spend + ₹100 saved", color = "#F59E0B", icon = "money", reward = "Treat yourself wisely", xpReward = 250),
        ChallengeEntity(title = "60-Day Self-Improvement", description = "Compound health, reading, and mindfulness across 2 months.", durationDays = 60, dailyTargetText = "80%+ daily completion", color = "#06B6D4", icon = "sparkle", reward = "Milestone celebration dinner", xpReward = 500),
        ChallengeEntity(title = "90-Day Personal Transformation", description = "Commit to one defining quarter of disciplined daily action.", durationDays = 90, dailyTargetText = "Daily habit execution", color = "#22C55E", icon = "trophy", reward = "Personal trophy upgrade", xpReward = 750),
        ChallengeEntity(title = "100-Day Coding Challenge", description = "Ship code, learn patterns, or solve problems for 100 days.", durationDays = 100, dailyTargetText = "60 min focused coding", color = "#6366F1", icon = "code", reward = "Portfolio launch party", xpReward = 750),
        ChallengeEntity(title = "365-Day Consistency Challenge", description = "Show up for yourself every day of an entire year.", durationDays = 365, dailyTargetText = "At least 1 habit daily", color = "#10B981", icon = "star", reward = "Legend status achieved", xpReward = 1500)
    )

    val defaultAchievements: List<AchievementEntity> = listOf(
        AchievementEntity(code = "FIRST_STEP", title = "First Step", description = "Complete your very first habit entry.", icon = "star", color = "#2563EB", targetCount = 1, xpBonus = 25),
        AchievementEntity(code = "FIRST_PERFECT", title = "First Perfect Day", description = "Complete every scheduled habit in a single day.", icon = "sparkle", color = "#22C55E", targetCount = 1, xpBonus = 50),
        AchievementEntity(code = "STREAK_7", title = "7-Day Streak", description = "Keep a habit streak going for 7 days.", icon = "flame", color = "#F59E0B", targetCount = 7, xpBonus = 100),
        AchievementEntity(code = "STREAK_21", title = "21-Day Streak", description = "Build a lasting neural pathway with 21 days.", icon = "bolt", color = "#7C3AED", targetCount = 21, xpBonus = 200),
        AchievementEntity(code = "STREAK_30", title = "30-Day Streak", description = "A full month of unbroken consistency.", icon = "trophy", color = "#22C55E", targetCount = 30, xpBonus = 500),
        AchievementEntity(code = "STREAK_50", title = "50-Day Streak", description = "Fifty straight days of disciplined effort.", icon = "shield", color = "#06B6D4", targetCount = 50, xpBonus = 600),
        AchievementEntity(code = "STREAK_100", title = "100-Day Streak", description = "Triple-digit mastery achieved.", icon = "trophy", color = "#F59E0B", targetCount = 100, xpBonus = 1000),
        AchievementEntity(code = "STREAK_365", title = "365-Day Streak", description = "One entire year of relentless dedication.", icon = "star", color = "#EC4899", targetCount = 365, xpBonus = 2000),
        AchievementEntity(code = "EARLY_BIRD", title = "Early Bird", description = "Complete 10 morning routine habits.", icon = "wake", color = "#F59E0B", targetCount = 10, xpBonus = 100),
        AchievementEntity(code = "FITNESS_FAN", title = "Fitness Enthusiast", description = "Complete 15 health or fitness habits.", icon = "fitness", color = "#EF4444", targetCount = 15, xpBonus = 150),
        AchievementEntity(code = "BOOK_LOVER", title = "Book Lover", description = "Complete 15 learning or reading habits.", icon = "read", color = "#A855F7", targetCount = 15, xpBonus = 150),
        AchievementEntity(code = "PROD_MASTER", title = "Productivity Master", description = "Complete 25 productivity entries.", icon = "target", color = "#2563EB", targetCount = 25, xpBonus = 200),
        AchievementEntity(code = "FIN_DISC", title = "Financial Discipline", description = "Complete 10 financial discipline entries.", icon = "money", color = "#22C55E", targetCount = 10, xpBonus = 150),
        AchievementEntity(code = "CONSISTENCY_CHAMP", title = "Consistency Champion", description = "Reach 100 total completed habit entries.", icon = "trophy", color = "#6366F1", targetCount = 100, xpBonus = 300),
        AchievementEntity(code = "COMEBACK_HERO", title = "Comeback Hero", description = "Log a completion after missing a previous day.", icon = "heart", color = "#EC4899", targetCount = 1, xpBonus = 100)
    )

    val defaultAffirmations: List<AffirmationEntity> = listOf(
        AffirmationEntity(text = "I am consistent, focused, and capable of achieving my goals.", category = "Consistency"),
        AffirmationEntity(text = "Small daily improvements create extraordinary long-term results.", category = "Discipline"),
        AffirmationEntity(text = "I honor the promises I make to myself.", category = "Confidence"),
        AffirmationEntity(text = "My mind is calm, sharp, and ready to solve meaningful problems.", category = "Mindset"),
        AffirmationEntity(text = "Every workout, glass of water, and page read invests in my future self.", category = "Health"),
        AffirmationEntity(text = "I choose progress over perfection every single day.", category = "Consistency"),
        AffirmationEntity(text = "I am in full control of my attention, energy, and time.", category = "Discipline"),
        AffirmationEntity(text = "Setbacks are feedback, never failure. I always bounce back stronger.", category = "Resilience"),
        AffirmationEntity(text = "I manage my finances with clarity, patience, and discipline.", category = "Financial"),
        AffirmationEntity(text = "I create value through deep, uninterrupted work.", category = "Career"),
        AffirmationEntity(text = "I welcome challenges as opportunities to level up.", category = "Growth"),
        AffirmationEntity(text = "I sleep deeply and wake up energized and purposeful.", category = "Sleep"),
        AffirmationEntity(text = "My habits automatically guide me toward the life I want.", category = "Consistency"),
        AffirmationEntity(text = "I am grateful for my health, my opportunities, and my momentum.", category = "Mindfulness"),
        AffirmationEntity(text = "Today I act with courage, kindness, and intention.", category = "Mindset"),
        AffirmationEntity(text = "I release distractions and focus completely on what matters most.", category = "Focus"),
        AffirmationEntity(text = "I steadily build wealth through smart daily decisions.", category = "Financial"),
        AffirmationEntity(text = "My body grows stronger and more energetic every week.", category = "Fitness"),
        AffirmationEntity(text = "I learn rapidly and apply knowledge with confidence.", category = "Learning"),
        AffirmationEntity(text = "One good decision right now changes the tone of my entire day.", category = "Discipline")
    )

    val defaultQuotes: List<MotivationalQuoteEntity> by lazy {
        val cats = listOf(
            "Discipline", "Success", "Consistency", "Confidence", "Fitness",
            "Career", "Financial growth", "Business", "Self-development", "Mindfulness"
        )
        val raw = listOf(
            // Discipline (21)
            q("Discipline is choosing between what you want now and what you want most.", "Abraham Lincoln", cats[0]),
            q("Self-command is the foundation upon which every lasting habit rests.", "Apex Habits", cats[0]),
            q("Motivation sparks the start; discipline finishes the race.", "Apex Habits", cats[0]),
            q("Do the hard work first and the rest of the day becomes lighter.", "Apex Habits", cats[0]),
            q("Structure creates freedom rather than taking it away.", "Apex Habits", cats[0]),
            q("The quiet repetitions done when nobody watches define your ceiling.", "Apex Habits", cats[0]),
            q("Keep the standard high even when the mood is low.", "Apex Habits", cats[0]),
            q("Win the first hour and the rest of the day follows your lead.", "Apex Habits", cats[0]),
            q("What you refuse to delay today becomes strength tomorrow.", "Apex Habits", cats[0]),
            q("A scheduled action defeats an endless intention.", "Apex Habits", cats[0]),
            q("Master your mornings and your evenings take care of themselves.", "Apex Habits", cats[0]),
            q("Short-term comfort often charges long-term regret.", "Apex Habits", cats[0]),
            q("Respect your calendar the way you respect an important promise.", "Apex Habits", cats[0]),
            q("Order in your routine brings quietness to your mind.", "Apex Habits", cats[0]),
            q("Effort compounded over months looks like talent from the outside.", "Apex Habits", cats[0]),
            q("Replace negotiation with execution.", "Apex Habits", cats[0]),
            q("Every completed block builds self-trust.", "Apex Habits", cats[0]),
            q("Guard your focus like a scarce natural resource.", "Apex Habits", cats[0]),
            q("Start before you feel completely ready.", "Apex Habits", cats[0]),
            q("Rest is part of the plan; quitting is not.", "Apex Habits", cats[0]),
            q("Standards rise the moment excuses disappear.", "Apex Habits", cats[0]),

            // Success (21)
            q("Success is the sum of small efforts repeated day in and day out.", "Robert Collier", cats[1]),
            q("Big breakthroughs are usually hidden inside boring fundamentals.", "Apex Habits", cats[1]),
            q("Define what winning today looks like before the day begins.", "Apex Habits", cats[1]),
            q("Focus on the system and the scoreboard will eventually respond.", "Apex Habits", cats[1]),
            q("Your future is built out of today's unglamorous decisions.", "Apex Habits", cats[1]),
            q("Success rewards patience paired with persistent action.", "Apex Habits", cats[1]),
            q("Measure progress against yesterday's version of you.", "Apex Habits", cats[1]),
            q("Clarity about priorities eliminates half the stress of ambition.", "Apex Habits", cats[1]),
            q("Excellence is a habit repeated until it feels natural.", "Apex Habits", cats[1]),
            q("Finish what you start, especially when it is 80 percent done.", "Apex Habits", cats[1]),
            q("Make your environment support the goals you claim to care about.", "Apex Habits", cats[1]),
            q("Momentum transforms heavy lifts into smooth habits.", "Apex Habits", cats[1]),
            q("A clear plan beats raw intensity over any long season.", "Apex Habits", cats[1]),
            q("Let your completed checklist speak louder than announcements.", "Apex Habits", cats[1]),
            q("Every milestone begins with one honest entry.", "Apex Habits", cats[1]),
            q("Great results grow from simple routines defended fiercely.", "Apex Habits", cats[1]),
            q("Ambition needs a daily schedule to become real.", "Apex Habits", cats[1]),
            q("Track what matters and ignore what only makes noise.", "Apex Habits", cats[1]),
            q("The right step repeated beats the giant leap attempted once.", "Apex Habits", cats[1]),
            q("Achievers review their habits as carefully as their goals.", "Apex Habits", cats[1]),
            q("Keep raising the floor before chasing a higher ceiling.", "Apex Habits", cats[1]),

            // Consistency (21)
            q("Small steps every day create extraordinary results.", "Apex Habits", cats[2]),
            q("Never miss twice; a single miss is a pause, two can become a slide.", "Apex Habits", cats[2]),
            q("Show up on average days so great days have a foundation.", "Apex Habits", cats[2]),
            q("Consistency turns ordinary ability into remarkable output.", "Apex Habits", cats[2]),
            q("A five-minute workout keeps the chain alive when energy is low.", "Apex Habits", cats[2]),
            q("Do not despise small beginnings or modest streaks.", "Apex Habits", cats[2]),
            q("Rhythm outlasts sporadic bursts of adrenaline.", "Apex Habits", cats[2]),
            q("Time magnifies whatever you repeat faithfully.", "Apex Habits", cats[2]),
            q("Ten pages a day builds a library in a single year.", "Apex Habits", cats[2]),
            q("Intensity impresses today; consistency wins the decade.", "Apex Habits", cats[2]),
            q("Shrink the habit, keep the streak, expand later.", "Apex Habits", cats[2]),
            q("Trust the slow compound curve of daily practice.", "Apex Habits", cats[2]),
            q("Showing up imperfectly still beats sitting on the sidelines.", "Apex Habits", cats[2]),
            q("Long streaks begin with protecting just one more day.", "Apex Habits", cats[2]),
            q("Steady water carves canyons through solid rock.", "Apex Habits", cats[2]),
            q("Reliability is the rarest competitive advantage.", "Apex Habits", cats[2]),
            q("Make your daily minimum impossible to fail.", "Apex Habits", cats[2]),
            q("Streaks are receipts for promises kept.", "Apex Habits", cats[2]),
            q("One calm checkmark keeps the whole engine humming.", "Apex Habits", cats[2]),
            q("Build a cadence you can sustain for years, not just weeks.", "Apex Habits", cats[2]),
            q("Consistency quietly removes self-doubt.", "Apex Habits", cats[2]),

            // Confidence (20)
            q("Confidence is earned by keeping small promises to yourself.", "Apex Habits", cats[3]),
            q("Action cures hesitation faster than endless planning.", "Apex Habits", cats[3]),
            q("Every completed habit is evidence of your capability.", "Apex Habits", cats[3]),
            q("Trust yourself enough to begin with the tools you have.", "Apex Habits", cats[3]),
            q("Courage grows every time you honor your own standards.", "Apex Habits", cats[3]),
            q("Your past mistakes do not hold voting rights over tomorrow.", "Apex Habits", cats[3]),
            q("Speak calmly, prepare thoroughly, and let results testify.", "Apex Habits", cats[3]),
            q("Self-respect starts the moment you treat your goals seriously.", "Apex Habits", cats[3]),
            q("Comparison steals energy that belongs to your own craft.", "Apex Habits", cats[3]),
            q("Build proof through daily behavior and confidence follows naturally.", "Apex Habits", cats[3]),
            q("Stand tall in your progress, even when it feels modest.", "Apex Habits", cats[3]),
            q("A steady routine anchors you through uncertain seasons.", "Apex Habits", cats[3]),
            q("You are more resilient than any single rough week.", "Apex Habits", cats[3]),
            q("Let curiosity outpace the fear of getting it wrong.", "Apex Habits", cats[3]),
            q("Honor your boundaries without apology.", "Apex Habits", cats[3]),
            q("Small victories stack into unshakeable belief.", "Apex Habits", cats[3]),
            q("Know your values and decisions become effortlessly clear.", "Apex Habits", cats[3]),
            q("Walk forward boldly; clarity arrives while in motion.", "Apex Habits", cats[3]),
            q("Treat yourself like someone worth investing in every day.", "Apex Habits", cats[3]),
            q("Real confidence is quiet, grounded, and repeatable.", "Apex Habits", cats[3]),

            // Fitness (20)
            q("Movement is the simplest upgrade you can give your brain today.", "Apex Habits", cats[4]),
            q("Strength is built one honest repetition at a time.", "Apex Habits", cats[4]),
            q("Take care of your body; it carries every dream you own.", "Apex Habits", cats[4]),
            q("A walk outdoors can solve problems a desk never will.", "Apex Habits", cats[4]),
            q("Hydrate early, stretch often, and recover deeply.", "Apex Habits", cats[4]),
            q("You rarely regret completing a workout once it is finished.", "Apex Habits", cats[4]),
            q("Sleep is the highest-leverage performance multiplier.", "Apex Habits", cats[4]),
            q("Fitness is not punishment; it is gratitude for what your body can do.", "Apex Habits", cats[4]),
            q("Ten thousand steps turn ordinary days into active ones.", "Apex Habits", cats[4]),
            q("Fuel for energy today rather than cravings for five minutes.", "Apex Habits", cats[4]),
            q("Mobility today prevents stiffness ten years from now.", "Apex Habits", cats[4]),
            q("Train for longevity as much as for strength.", "Apex Habits", cats[4]),
            q("Lace up first; the motivation usually catches up by mile one.", "Apex Habits", cats[4]),
            q("Consistency in the gym beats heroic weekend sessions.", "Apex Habits", cats[4]),
            q("Strong posture shifts how you think and breathe.", "Apex Habits", cats[4]),
            q("Every glass of water supports clearer focus.", "Apex Habits", cats[4]),
            q("Energy grows when you spend it purposefully.", "Apex Habits", cats[4]),
            q("Progress photos tell stories scales often miss.", "Apex Habits", cats[4]),
            q("Sweat cleanses stress faster than scrolling ever could.", "Apex Habits", cats[4]),
            q("Your future knees, lungs, and heart thank you for moving today.", "Apex Habits", cats[4]),

            // Career (20)
            q("Craftsmanship sets you apart long after trends fade.", "Apex Habits", cats[5]),
            q("Dedicate one uninterrupted hour daily to mastering your core skill.", "Apex Habits", cats[5]),
            q("Write clearly, ship reliably, and communicate proactively.", "Apex Habits", cats[5]),
            q("Curiosity keeps your career permanently adaptable.", "Apex Habits", cats[5]),
            q("Solve hard problems cheerfully and opportunities find you.", "Apex Habits", cats[5]),
            q("Document your progress; achievements deserve accurate memory.", "Apex Habits", cats[5]),
            q("Seek feedback early while changes are still inexpensive.", "Apex Habits", cats[5]),
            q("One thoughtful connection a week compounds into a powerful network.", "Apex Habits", cats[5]),
            q("Deep work produces outputs shallow multitasking cannot imitate.", "Apex Habits", cats[5]),
            q("Stay humble enough to learn from every teammate.", "Apex Habits", cats[5]),
            q("Reputation is built in quiet deliveries and honest deadlines.", "Apex Habits", cats[5]),
            q("Invest 30 minutes daily into skills your future role demands.", "Apex Habits", cats[5]),
            q("Take ownership of outcomes, not just assigned tasks.", "Apex Habits", cats[5]),
            q("Simplify complex ideas until everyone in the room understands.", "Apex Habits", cats[5]),
            q("Mentor someone behind you and sharpen your own mastery.", "Apex Habits", cats[5]),
            q("Build projects that prove what your resume merely states.", "Apex Habits", cats[5]),
            q("Calm execution under pressure becomes your signature trait.", "Apex Habits", cats[5]),
            q("Prepare five minutes before every key conversation.", "Apex Habits", cats[5]),
            q("Leave every codebase and workspace better than you found it.", "Apex Habits", cats[5]),
            q("Consistent learning keeps your ceiling moving upward.", "Apex Habits", cats[5]),

            // Financial growth (20)
            q("Track every rupee before wondering where it went.", "Apex Habits", cats[6]),
            q("Wealth is the quiet gap between what you earn and what you spend.", "Apex Habits", cats[6]),
            q("Small automated savings beat large promises postponed until next year.", "Apex Habits", cats[6]),
            q("Pause twenty-four hours before making non-essential purchases.", "Apex Habits", cats[6]),
            q("Financial peace feels better than flashy upgrades.", "Apex Habits", cats[6]),
            q("Time in the market rewards calm, disciplined habits.", "Apex Habits", cats[6]),
            q("A budget is permission to spend intentionally on what matters.", "Apex Habits", cats[6]),
            q("Avoid lifestyle creep every time income rises.", "Apex Habits", cats[6]),
            q("Audit subscriptions once a quarter and reclaim quiet leaks.", "Apex Habits", cats[6]),
            q("Invest in skills first; they pay the highest recurring dividends.", "Apex Habits", cats[6]),
            q("Every impulse skipped funds real freedom later.", "Apex Habits", cats[6]),
            q("Build an emergency cushion before chasing bold risks.", "Apex Habits", cats[6]),
            q("Compound interest works silently for patient savers.", "Apex Habits", cats[6]),
            q("Know your numbers so money stays a tool, never a mystery.", "Apex Habits", cats[6]),
            q("Generosity feels richer when backed by strong stewardship.", "Apex Habits", cats[6]),
            q("Cook at home more often; both your wallet and health rejoice.", "Apex Habits", cats[6]),
            q("Long-term goals deserve short-term spending caps.", "Apex Habits", cats[6]),
            q("Save first, live comfortably on the remainder.", "Apex Habits", cats[6]),
            q("Simple financial habits defeat complicated schemes.", "Apex Habits", cats[6]),
            q("Financial discipline today buys options tomorrow.", "Apex Habits", cats[6]),

            // Business (20)
            q("Talk to real users every week and build what truly helps them.", "Apex Habits", cats[7]),
            q("Daily outreach prevents unpredictable income valleys.", "Apex Habits", cats[7]),
            q("Follow-up is where most abandoned opportunities quietly close.", "Apex Habits", cats[7]),
            q("Deliver slightly more value than promised every single time.", "Apex Habits", cats[7]),
            q("Consistent publishing builds trust long before someone buys.", "Apex Habits", cats[7]),
            q("Protect one block daily to work on the business, not just inside it.", "Apex Habits", cats[7]),
            q("Cash flow sustains great ideas long enough to mature.", "Apex Habits", cats[7]),
            q("Systems turn heroic effort into repeatable quality.", "Apex Habits", cats[7]),
            q("Listen closely to customer friction; it maps your next feature.", "Apex Habits", cats[7]),
            q("Keep promises crisp and delivery timelines realistic.", "Apex Habits", cats[7]),
            q("Ship version one, gather honest feedback, iterate relentlessly.", "Apex Habits", cats[7]),
            q("Strong relationships outlast aggressive sales tactics.", "Apex Habits", cats[7]),
            q("Measure results weekly so pivots happen while stakes are small.", "Apex Habits", cats[7]),
            q("Simplify your offer until clients immediately see its value.", "Apex Habits", cats[7]),
            q("Consistency in marketing compounds into effortless referrals.", "Apex Habits", cats[7]),
            q("Solve one narrow painful problem remarkably well.", "Apex Habits", cats[7]),
            q("Respect your time and pricing becomes clearer.", "Apex Habits", cats[7]),
            q("Document repeatable processes as soon as they succeed twice.", "Apex Habits", cats[7]),
            q("Great businesses are built from disciplined daily habits.", "Apex Habits", cats[7]),
            q("Reinvest patience and profits into compounding assets.", "Apex Habits", cats[7]),

            // Self-development (20)
            q("Who you become through the process matters more than any single prize.", "Apex Habits", cats[8]),
            q("Journal to untangle noisy thoughts into clear insights.", "Apex Habits", cats[8]),
            q("Read across disciplines to connect unexpected ideas.", "Apex Habits", cats[8]),
            q("Reflect weekly: keep what works, refine what drags.", "Apex Habits", cats[8]),
            q("Choose books, rooms, and routines that raise your curiosity.", "Apex Habits", cats[8]),
            q("Replace harsh self-criticism with honest curiosity.", "Apex Habits", cats[8]),
            q("Growth feels slightly uncomfortable right before it feels empowering.", "Apex Habits", cats[8]),
            q("Unlearn outdated assumptions as enthusiastically as you learn new facts.", "Apex Habits", cats[8]),
            q("Your attention is your life; spend it with care.", "Apex Habits", cats[8]),
            q("Write down lessons from tough days so you only pay tuition once.", "Apex Habits", cats[8]),
            q("Every quiet hour of reflection saves ten hours of confusion.", "Apex Habits", cats[8]),
            q("Cultivate patience while building skills that genuinely matter.", "Apex Habits", cats[8]),
            q("Curate inputs thoughtfully; minds mirror what they consume.", "Apex Habits", cats[8]),
            q("Celebrate effort and honesty alongside outcomes.", "Apex Habits", cats[8]),
            q("Ask better questions and better answers naturally arrive.", "Apex Habits", cats[8]),
            q("Take full responsibility for the energy you carry into a room.", "Apex Habits", cats[8]),
            q("Practice saying no gracefully so your yes carries power.", "Apex Habits", cats[8]),
            q("Design your mornings around intention rather than notifications.", "Apex Habits", cats[8]),
            q("Keep learning alive long after formal school ends.", "Apex Habits", cats[8]),
            q("One honest reflection each night compounds into rare wisdom.", "Apex Habits", cats[8]),

            // Mindfulness (20)
            q("Pause, breathe deeply, and return to the present moment.", "Apex Habits", cats[9]),
            q("Peace grows when you release what sits outside your control.", "Apex Habits", cats[9]),
            q("Gratitude transforms enough into abundance.", "Apex Habits", cats[9]),
            q("Silence is not empty; it is where clarity settles back in.", "Apex Habits", cats[9]),
            q("Observe stress without letting it write your next action.", "Apex Habits", cats[9]),
            q("Eat one meal today without screens and notice every detail.", "Apex Habits", cats[9]),
            q("A calm breath creates space between stimulus and response.", "Apex Habits", cats[9]),
            q("Notice three ordinary things worth appreciating right now.", "Apex Habits", cats[9]),
            q("Let go of rushing through moments you waited months to enjoy.", "Apex Habits", cats[9]),
            q("Your nervous system thrives on predictable, gentle evenings.", "Apex Habits", cats[9]),
            q("Listen to understand, not merely to prepare a reply.", "Apex Habits", cats[9]),
            q("Protect quiet mornings before the world starts asking for favors.", "Apex Habits", cats[9]),
            q("Stillness sharpens perception faster than constant motion.", "Apex Habits", cats[9]),
            q("Be fully where your feet stand right now.", "Apex Habits", cats[9]),
            q("Slow down to see what speed hides from you.", "Apex Habits", cats[9]),
            q("Kindness toward yourself creates kindness toward everyone else.", "Apex Habits", cats[9]),
            q("Close mental tabs before climbing into bed.", "Apex Habits", cats[9]),
            q("Nature resets perspective without asking for a password.", "Apex Habits", cats[9]),
            q("Every exhale is permission to soften tension.", "Apex Habits", cats[9]),
            q("Live deliberately, one mindful habit at a time.", "Apex Habits", cats[9])
        )
        raw
    }

    private fun q(text: String, author: String, cat: String) =
        MotivationalQuoteEntity(text = text, author = author, category = cat)
}
