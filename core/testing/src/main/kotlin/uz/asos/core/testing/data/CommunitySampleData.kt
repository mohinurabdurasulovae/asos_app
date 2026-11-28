/*
 * CommunitySampleData.kt
 * Module: :core:testing   ·   Work package: WP-12
 *
 * Sample Hamjamiyat / Muhokama data matching the design canvas (Hamjamiyat.dc.html, Post.dc.html).
 */
package uz.asos.core.testing.data

import uz.asos.core.model.community.BestAnswer
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.CommunityRef
import uz.asos.core.model.community.PostAuthor
import uz.asos.core.model.community.PostDetail
import uz.asos.core.model.community.PostPage
import uz.asos.core.model.community.PostStatus
import uz.asos.core.model.community.PostSummary
import uz.asos.core.model.constitution.ArticleRef

object CommunitySampleData {

    val communities = listOf(
        Community(1, "uy-joy", "Uy-joy", "Ijara, kommunal, qo‘shnilar", "teal", 2400, 310, isMember = false),
        Community(2, "talim", "Ta’lim", "Maktab, OTM, kontrakt", "brand", 1800, 220, isMember = true),
        Community(3, "mehnat", "Mehnat", "Ish, maosh, ta’til", "orange", 1500, 180, isMember = false),
        Community(4, "oila", "Oila", "Nikoh, bolalar, meros", "pink", 1200, 140, isMember = false),
        Community(5, "sud", "Sud", "Sud jarayoni, advokatlar", "purple", 900, 95, isMember = false),
    )

    val anonymous = PostAuthor(id = null, name = "Anonim", initials = "", isAnonymous = true, isLawyer = false, lawyerId = null, isVerified = false)
    val lawyer = PostAuthor(id = 40, name = "Sardor Rahimov", initials = "SR", isAnonymous = false, isLawyer = true, lawyerId = 3, isVerified = true)
    private fun user(id: Int, name: String, initials: String) =
        PostAuthor(id = id, name = name, initials = initials, isAnonymous = false, isLawyer = false, lawyerId = null, isVerified = false)

    val posts = listOf(
        PostSummary(
            id = 101,
            title = "Uy egasi ruxsatsiz kvartiraga kirib turibdi. Bu qonuniymi?",
            excerpt = "Ijarada yashayman. Uy egasi kalit nusxasini saqlab qolgan va men yo‘qligimda kirib, narsalarimni ko‘rib ketyapti…",
            tags = listOf("ijara", "uy-joy daxlsizligi"),
            upvotes = 128,
            commentCount = 34,
            status = PostStatus.ANSWERED,
            createdAt = "2026-11-28 13:00:00",
            author = anonymous,
            community = CommunityRef("uy-joy", "Uy-joy", "teal"),
            article = ArticleRef(31, "31-modda", "31-modda"),
            bestAnswer = BestAnswer(501, "31-modda uy-joy daxlsizligini kafolatlaydi. Avval uy egasiga yozma ogohlantirish yuboring…", isLawyer = true, authorName = "Sardor Rahimov"),
            myVote = 1,
            isSaved = false,
        ),
        PostSummary(
            id = 102,
            title = "Kontrakt to‘lovi kechiksa, talabani darsga kiritmaslik mumkinmi?",
            excerpt = "To‘lovning ikkinchi qismini ikki haftaga kechiktirdim. Dekanat imtihonlarga kiritmasligini aytdi.",
            tags = emptyList(),
            upvotes = 76,
            commentCount = 19,
            status = PostStatus.AWAITING_LAWYER,
            createdAt = "2026-11-28 10:00:00",
            author = user(12, "Jasur T.", "JT"),
            community = CommunityRef("talim", "Ta’lim", "brand"),
            article = null,
            bestAnswer = null,
            myVote = 0,
            isSaved = false,
        ),
    )

    val page = PostPage(items = posts, page = 1, hasMore = false)

    val reply = Comment(
        id = 503, parentId = 502, body = "Qulfni almashtirishdan oldin shartnomani tekshiring.",
        isDeleted = false, upvotes = 31, isBest = false, isLawyer = true, lawyerSpecialties = listOf("Uy-joy"),
        createdAt = "2026-11-28 14:10:00", author = lawyer, article = null, isMine = false, replies = emptyList(), replyCount = 0,
    )

    val comments = listOf(
        Comment(
            id = 501, parentId = null,
            body = "Konstitutsiyaning 31-moddasi uy-joy daxlsizligini kafolatlaydi.",
            isDeleted = false, upvotes = 96, isBest = true, isLawyer = true, lawyerSpecialties = listOf("Uy-joy ishlari"),
            createdAt = "2026-11-28 14:00:00", author = lawyer, article = ArticleRef(31, "Shaxsiy hayot va uy-joy daxlsizligi", "31-modda"),
            isMine = false, replies = emptyList(), replyCount = 0,
        ),
        Comment(
            id = 502, parentId = null,
            body = "Menda ham shunday bo‘lgan. Qulfni almashtirib, uy egasiga xabar berdim.",
            isDeleted = false, upvotes = 24, isBest = false, isLawyer = false, lawyerSpecialties = emptyList(),
            createdAt = "2026-11-28 14:00:00", author = user(21, "kamola_88", "KA"), article = null,
            isMine = false, replies = listOf(reply), replyCount = 1,
        ),
    )

    val detail = PostDetail(
        summary = posts.first(),
        body = "Ijaradagi kvartirada yashayman. Uy egasi kalit nusxasini saqlab qolgan. Nima qilsam bo‘ladi?",
        isMine = false,
        disclaimer = "Bu umumiy ma’lumot. Aniq vaziyatingiz bo‘yicha shaxsiy maslahat oling.",
        comments = comments,
    )
}
