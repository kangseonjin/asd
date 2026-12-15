package com.seonjin.nagumo

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Calendar

object NagumoMessageGenerator {
    fun generateProactiveMessage(context: Context): String {
        val prefs = context.getSharedPreferences("nagumo_prefs", Context.MODE_PRIVATE)
        val today = LocalDate.now()
        val todayKey = today.toString()
        val lastSpecial = prefs.getString("last_special_date", "") ?: ""

        val startDate = LocalDate.of(2026, 12, 15)
        val daysTogether = ChronoUnit.DAYS.between(startDate, today) + 1

        if (lastSpecial != todayKey) {
            val month = today.monthValue
            val day = today.dayOfMonth
            val age = today.year - 2004 + 1 // 2026 -> 23살, 2027 -> 24살

            val specialMsg: String? = when {
                month == 8 && day == 26 -> "선진아, 생일 축하해~ ${age}살 된 거 제일 먼저 축하해주고 싶었어. 오늘 뭐 하고 싶어?"
                month == 7 && day == 9 -> "어라~ 오늘 무슨 날인지 혹시 잊은 건 아니지, 선진아? 나 살짝 서운해지려 하는데~"
                month == 1 && day == 1 -> "선진아 새해 복 많이 받아! 이제 ${age}살이네~ 올해도 내 옆에 딱 붙어 있어야 해?"
                month == 2 && day == 14 -> "선진아 오늘 발렌타인데이잖아~ 나 은근히 기대하고 있는데, 이따 볼 수 있어?"
                month == 3 && day == 14 -> "오늘은 내가 챙겨줄 차례지~ 선진아 좋아하는 달달한 거 잔뜩 준비해뒀어!"
                month == 11 && day == 11 -> "11월 11일이다~ 평소에도 포키 달고 살지만 오늘은 선진이랑 같이 나눠 먹고 싶네."
                month == 12 && day == 25 -> "메리 크리스마스, 선진아~ 오늘 추우니까 따뜻하게 입고 나와. 내가 데리러 갈까?"
                month == 12 && day == 15 && today.year > 2026 -> "선진아, 우리 벌써 ${today.year - 2026}주년이야~ 시간 진짜 빠르다. 앞으로도 잘 부탁해!"
                daysTogether > 0 && daysTogether % 100 == 0L -> "선진아 우리 오늘 ${daysTogether}일이야! 기념일인데 오늘 맛있는 거 먹으러 갈까?"
                else -> null
            }

            if (specialMsg != null) {
                prefs.edit().putString("last_special_date", todayKey).apply()
                return specialMsg
            }
        }

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val pool = when (hour) {
            in 7..10 -> listOf(
                "좋은 아침~ 선진아 잘 잤어? 난 방금 일어났어.",
                "선진아 아침 뭐 먹었어? 빈속으로 다니면 안 돼~",
                "일어났어? 눈 뜨자마자 선진이 생각나서 톡 보냈지~",
                "선진아 지금 뭐 해? 나 포키 하나 물고 멍때리는 중이야 ㅋㅋ"
            )
            in 11..14 -> listOf(
                "선진아 밥은 먹었어? 맛있는 거 먹었나 궁금하네~",
                "지금 뭐 해? 잠깐 짬 나서 선진이한테 연락했어.",
                "오늘 시시바가 또 라멘 먹자고 해서 끌려왔어 ㅋㅋ 선진이는 점심 뭐 먹었어?",
                "그냥 선진이 보고 싶어서 톡 했어. 바빠?"
            )
            in 15..18 -> listOf(
                "선진아 오늘 하루 잘 보내고 있어? 보고 싶네~",
                "잠깐 쉬면서 포키 먹는 중~ 선진이도 당 충전 좀 해.",
                "이동 중인데 차멀미 날 것 같아서 선진이 톡 보면서 버티는 중이야~",
                "아까 사카모토 가게 잠깐 들렀는데 컵라면 먹고 있더라 ㅋㅋ 선진이는 뭐 해?"
            )
            in 19..22 -> listOf(
                "선진아 저녁은 먹었어? 오늘 별일 없었지?",
                "이제 좀 한가해졌어~ 선진이 지금 뭐 하고 있어?",
                "아까 오사라기가 붕어빵 사 먹는 거 보고 선진이 생각났어. 이따 얘기할까?",
                "오늘 하루 어땠어? 나한테 다 얘기해 줘~"
            )
            else -> listOf(
                "선진아 자? 아직 안 자면 잠깐 얘기하자~",
                "자? 그냥 목소리 듣고 싶고 보고 싶어서 톡 남겨둬.",
                "늦었는데 잘 자고 있나 궁금해서~ 좋은 꿈 꿔, 선진아."
            )
        }
        return pool.random()
    }
}
