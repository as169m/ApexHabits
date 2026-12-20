package com.example.data.backup

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.room.withTransaction
import com.example.data.local.database.ApexHabitsDatabase
import com.example.data.local.entities.*
import com.example.domain.calculator.StreakEngine
import com.example.domain.model.EntryStatus
import com.example.security.SecurityManager
import com.example.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class RestoreResult(
    val habitsRestored: Int,
    val entriesRestored: Int,
    val journalsRestored: Int
)

class BackupAndReportManager(
    private val context: Context,
    private val db: ApexHabitsDatabase
) {

    suspend fun exportJson(password: String? = null): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "Apex Habits")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        db.userProfileDao().getProfile()?.let { p ->
            root.put("profile", JSONObject().apply {
                put("name", p.name)
                put("bio", p.bio)
                put("wakeUpTime", p.wakeUpTime)
                put("bedtime", p.bedtime)
                put("preferredReminderTime", p.preferredReminderTime)
                put("firstDayOfWeek", p.firstDayOfWeek)
                put("avatarEmoji", p.avatarEmoji)
                put("memberSince", p.memberSince)
                put("whyIStarted", p.whyIStarted)
                put("personalVision", p.personalVision)
            })
        }

        val catsArr = JSONArray()
        db.categoryDao().getAll().forEach { c ->
            catsArr.put(JSONObject().apply {
                put("id", c.id); put("name", c.name); put("icon", c.icon)
                put("color", c.color); put("sortOrder", c.sortOrder); put("isCustom", c.isCustom)
            })
        }
        root.put("categories", catsArr)

        val habitsArr = JSONArray()
        db.habitDao().getAllHabits().forEach { h ->
            habitsArr.put(JSONObject().apply {
                put("id", h.id); put("name", h.name); put("description", h.description)
                put("icon", h.icon); put("emoji", h.emoji); put("color", h.color)
                put("categoryId", h.categoryId ?: JSONObject.NULL)
                put("habitType", h.habitType); put("targetValue", h.targetValue)
                put("targetUnit", h.targetUnit); put("stepValue", h.stepValue)
                put("priority", h.priority); put("startDate", h.startDate)
                put("endDate", h.endDate ?: JSONObject.NULL)
                put("timeOfDay", h.timeOfDay); put("motivation", h.motivation)
                put("reward", h.reward); put("sortOrder", h.sortOrder)
                put("isActive", h.isActive); put("isArchived", h.isArchived)
            })
        }
        root.put("habits", habitsArr)

        val schedArr = JSONArray()
        db.scheduleDao().getAll().forEach { s ->
            schedArr.put(JSONObject().apply {
                put("habitId", s.habitId); put("recurrenceType", s.recurrenceType)
                put("weekdaysCsv", s.weekdaysCsv); put("intervalDays", s.intervalDays)
                put("targetPerPeriod", s.targetPerPeriod); put("monthDaysCsv", s.monthDaysCsv)
            })
        }
        root.put("schedules", schedArr)

        val entriesArr = JSONArray()
        db.entryDao().getAll().forEach { e ->
            entriesArr.put(JSONObject().apply {
                put("habitId", e.habitId); put("entryDate", e.entryDate)
                put("targetSnapshot", e.targetSnapshot); put("currentValue", e.currentValue)
                put("status", e.status); put("notes", e.notes)
                put("setbackCount", e.setbackCount)
            })
        }
        root.put("entries", entriesArr)

        val journalsArr = JSONArray()
        db.journalDao().getAllJournals().forEach { j ->
            journalsArr.put(JSONObject().apply {
                put("entryDate", j.entryDate); put("mood", j.mood)
                put("energyLevel", j.energyLevel); put("stressLevel", j.stressLevel)
                put("sleepHours", j.sleepHours); put("achievements", j.achievements)
                put("gratefulFor", j.gratefulFor); put("lessonsLearned", j.lessonsLearned)
                put("improvements", j.improvements); put("tomorrowPriorities", j.tomorrowPriorities)
                put("personalNotes", j.personalNotes)
            })
        }
        root.put("journals", journalsArr)

        val raw = root.toString(2)
        if (!password.isNullOrBlank()) SecurityManager.encryptWithPassword(raw, password) else raw
    }

    suspend fun restoreFromJson(payload: String, password: String? = null, replaceExisting: Boolean): RestoreResult =
        withContext(Dispatchers.IO) {
            val jsonText = if (payload.trimStart().startsWith("APEXENC1:")) {
                require(!password.isNullOrBlank()) { "Password required to unlock encrypted backup." }
                SecurityManager.decryptWithPassword(payload.trim(), password)
            } else payload

            val root = JSONObject(jsonText)
            require(root.optString("app") == "Apex Habits" && root.has("habits")) {
                "Invalid Apex Habits backup file."
            }

            var habitsCount = 0
            var entriesCount = 0
            var journalsCount = 0

            db.withTransaction {
                if (replaceExisting) {
                    db.entryDao().deleteAll()
                    db.habitDao().deleteAll()
                }
                root.optJSONObject("profile")?.let { p ->
                    db.userProfileDao().upsert(
                        UserProfileEntity(
                            name = p.optString("name", "Champion"),
                            bio = p.optString("bio", ""),
                            wakeUpTime = p.optString("wakeUpTime", "06:30"),
                            bedtime = p.optString("bedtime", "22:30"),
                            preferredReminderTime = p.optString("preferredReminderTime", "08:00"),
                            firstDayOfWeek = p.optInt("firstDayOfWeek", 1),
                            avatarEmoji = p.optString("avatarEmoji", "🚀"),
                            memberSince = p.optString("memberSince", DateUtils.todayIso()),
                            whyIStarted = p.optString("whyIStarted", ""),
                            personalVision = p.optString("personalVision", "")
                        )
                    )
                }

                val habitIdMap = mutableMapOf<Long, Long>()
                val habitsArr = root.optJSONArray("habits") ?: JSONArray()
                val existingNames = db.habitDao().getAllHabits().associateBy { it.name.lowercase() }

                for (i in 0 until habitsArr.length()) {
                    val o = habitsArr.getJSONObject(i)
                    val oldId = o.getLong("id")
                    val name = o.getString("name")
                    val dup = if (!replaceExisting) existingNames[name.lowercase()] else null
                    if (dup != null) {
                        habitIdMap[oldId] = dup.id
                        continue
                    }
                    val newId = db.habitDao().insert(
                        HabitEntity(
                            name = name,
                            description = o.optString("description", ""),
                            icon = o.optString("icon", "check"),
                            emoji = o.optString("emoji", ""),
                            color = o.optString("color", "#2563EB"),
                            categoryId = if (o.isNull("categoryId")) null else o.optLong("categoryId"),
                            habitType = o.optString("habitType", "YES_NO"),
                            targetValue = o.optDouble("targetValue", 1.0),
                            targetUnit = o.optString("targetUnit", "times"),
                            stepValue = o.optDouble("stepValue", 1.0),
                            priority = o.optString("priority", "MEDIUM"),
                            startDate = o.optString("startDate", DateUtils.todayIso()),
                            endDate = if (o.isNull("endDate")) null else o.optString("endDate"),
                            timeOfDay = o.optString("timeOfDay", "MORNING"),
                            motivation = o.optString("motivation", ""),
                            reward = o.optString("reward", ""),
                            sortOrder = o.optInt("sortOrder", i),
                            isActive = o.optBoolean("isActive", true),
                            isArchived = o.optBoolean("isArchived", false)
                        )
                    )
                    habitIdMap[oldId] = newId
                    habitsCount++
                }

                val schedArr = root.optJSONArray("schedules") ?: JSONArray()
                for (i in 0 until schedArr.length()) {
                    val o = schedArr.getJSONObject(i)
                    val mapped = habitIdMap[o.getLong("habitId")] ?: continue
                    db.scheduleDao().upsert(
                        HabitScheduleEntity(
                            habitId = mapped,
                            recurrenceType = o.optString("recurrenceType", "DAILY"),
                            weekdaysCsv = o.optString("weekdaysCsv", "1,2,3,4,5,6,7"),
                            intervalDays = o.optInt("intervalDays", 2),
                            targetPerPeriod = o.optInt("targetPerPeriod", 3),
                            monthDaysCsv = o.optString("monthDaysCsv", "1,15")
                        )
                    )
                }

                val entriesArr = root.optJSONArray("entries") ?: JSONArray()
                for (i in 0 until entriesArr.length()) {
                    val o = entriesArr.getJSONObject(i)
                    val mapped = habitIdMap[o.getLong("habitId")] ?: continue
                    val date = o.getString("entryDate")
                    if (!replaceExisting && db.entryDao().getOne(mapped, date, 0) != null) continue
                    db.entryDao().upsert(
                        HabitEntryEntity(
                            habitId = mapped,
                            entryDate = date,
                            scheduledOccurrenceId = 0,
                            targetSnapshot = o.optDouble("targetSnapshot", 1.0),
                            currentValue = o.optDouble("currentValue", 0.0),
                            status = o.optString("status", "PENDING"),
                            notes = o.optString("notes", ""),
                            setbackCount = o.optInt("setbackCount", 0)
                        )
                    )
                    entriesCount++
                }

                val journalsArr = root.optJSONArray("journals") ?: JSONArray()
                for (i in 0 until journalsArr.length()) {
                    val o = journalsArr.getJSONObject(i)
                    db.journalDao().upsertJournal(
                        JournalEntryEntity(
                            entryDate = o.getString("entryDate"),
                            mood = o.optString("mood", "NEUTRAL"),
                            energyLevel = o.optInt("energyLevel", 3),
                            stressLevel = o.optInt("stressLevel", 3),
                            sleepHours = o.optDouble("sleepHours", 7.5).toFloat(),
                            achievements = o.optString("achievements", ""),
                            gratefulFor = o.optString("gratefulFor", ""),
                            lessonsLearned = o.optString("lessonsLearned", ""),
                            improvements = o.optString("improvements", ""),
                            tomorrowPriorities = o.optString("tomorrowPriorities", ""),
                            personalNotes = o.optString("personalNotes", "")
                        )
                    )
                    journalsCount++
                }
            }
            RestoreResult(habitsCount, entriesCount, journalsCount)
        }

    suspend fun exportCsv(): String = withContext(Dispatchers.IO) {
        val habits = db.habitDao().getAllHabits().associateBy { it.id }
        val entries = db.entryDao().getAll()
        val sb = StringBuilder()
        sb.appendLine("Date,Habit,Type,Status,Value,Target,Unit,Notes")
        entries.forEach { e ->
            val h = habits[e.habitId]
            val name = (h?.name ?: "Habit #${e.habitId}").replace(",", " ")
            val notes = e.notes.replace(",", " ").replace("\n", " ")
            sb.appendLine("${e.entryDate},\"$name\",${h?.habitType ?: ""},${e.status},${e.currentValue},${e.targetSnapshot},${h?.targetUnit ?: ""},\"$notes\"")
        }
        sb.toString()
    }

    suspend fun generatePdfReport(isYearly: Boolean): File = withContext(Dispatchers.IO) {
        val today = DateUtils.todayIso()
        val start = if (isYearly) DateUtils.addDays(today, -364) else DateUtils.addDays(today, -29)
        val profile = db.userProfileDao().getProfile()
        val habits = db.habitDao().getAllHabits().filter { !it.isArchived }
        val schedules = db.scheduleDao().getAll().associateBy { it.habitId }
        val versions = db.scheduleDao().getAllVersions().groupBy { it.habitId }
        val entries = db.entryDao().getAll()
        val pauses = db.auxDao().getAllPauses().groupBy { it.habitId }
        val totalXp = db.gamificationDao().getTotalXp()

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Header Banner
        val bannerPaint = Paint().apply { color = Color.parseColor("#0B1120") }
        canvas.drawRect(0f, 0f, 595f, 118f, bannerPaint)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 24f; isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8"); textSize = 12f
        }
        canvas.drawText("APEX HABITS — ${if (isYearly) "YEARLY" else "MONTHLY"} REPORT", 36f, 52f, titlePaint)
        canvas.drawText("Prepared for: ${profile?.name ?: "Champion"}  ·  Range: $start to $today  ·  Total XP: $totalXp", 36f, 82f, subPaint)

        // Summary boxes
        val rangeEntries = entries.filter { it.entryDate in start..today }
        val completed = rangeEntries.count { it.status == EntryStatus.COMPLETED.name }
        val skipped = rangeEntries.count { it.status == EntryStatus.SKIPPED.name }

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        val metricTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569"); textSize = 10f; isFakeBoldText = true }
        val metricVal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A"); textSize = 20f; isFakeBoldText = true }

        val boxes = listOf(
            "ACTIVE HABITS" to "${habits.size}",
            "COMPLETED" to "$completed",
            "SKIPPED" to "$skipped",
            "TOTAL XP" to "$totalXp"
        )
        boxes.forEachIndexed { idx, (lbl, v) ->
            val left = 36f + idx * 133f
            canvas.drawRoundRect(left, 140f, left + 123f, 206f, 10f, 10f, cardPaint)
            canvas.drawText(lbl, left + 12f, 162f, metricTitle)
            canvas.drawText(v, left + 12f, 190f, metricVal)
        }

        // Habit table
        var y = 248f
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A"); textSize = 14f; isFakeBoldText = true
        }
        canvas.drawText("Habit Consistency & Streaks", 36f, y, sectionPaint)
        y += 22f
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E293B"); textSize = 11f }
        val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        val barFg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2563EB") }

        habits.take(18).forEach { h ->
            val st = StreakEngine.calculateStats(h, schedules[h.id], versions[h.id].orEmpty(), entries.filter { it.habitId == h.id }, pauses[h.id].orEmpty(), today)
            val pct = (st.completionRate * 100).toInt()
            canvas.drawText(h.name.take(32), 36f, y, rowPaint)
            canvas.drawRoundRect(250f, y - 9f, 410f, y + 1f, 5f, 5f, barBg)
            canvas.drawRoundRect(250f, y - 9f, 250f + 160f * st.completionRate, y + 1f, 5f, 5f, barFg)
            canvas.drawText("$pct%  ·  ${st.currentStreak}d (best ${st.longestStreak}d)", 424f, y, rowPaint)
            y += 24f
        }

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); textSize = 10f }
        canvas.drawText("Generated locally offline by Apex Habits · Zero cloud transmission.", 36f, 810f, footerPaint)

        pdf.finishPage(page)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "apex_habits_${if (isYearly) "yearly" else "monthly"}_$today.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        file
    }

    fun writeTempExport(fileName: String, content: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        return File(dir, fileName).apply { writeText(content) }
    }
}
