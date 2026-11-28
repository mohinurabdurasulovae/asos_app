/*
 * CommunityMappers.kt
 * Module: :core:data   ·   Work package: WP-12
 *
 * DTO → core:model mappers for Hamjamiyat.
 */
package uz.asos.core.data.mapper

import uz.asos.core.model.community.BestAnswer
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.CommunityRef
import uz.asos.core.model.community.PostAuthor
import uz.asos.core.model.community.PostDetail
import uz.asos.core.model.community.PostStatus
import uz.asos.core.model.community.PostSummary
import uz.asos.core.network.dto.CommentDto
import uz.asos.core.network.dto.CommunityDto
import uz.asos.core.network.dto.PostAuthorDto
import uz.asos.core.network.dto.PostBriefDto

internal fun CommunityDto.asModel() = Community(
    id = id,
    slug = slug,
    title = title,
    description = description?.takeIf { it.isNotBlank() },
    tone = tone,
    memberCount = memberCount,
    postCount = postCount,
    isMember = isMember,
)

internal fun PostAuthorDto.asModel() = PostAuthor(
    id = id.takeUnless { isAnonymous },
    name = if (isAnonymous) "Anonim" else name.ifBlank { username ?: "Anonim" },
    initials = initials.ifBlank { initialsOf(name) },
    isAnonymous = isAnonymous,
    isLawyer = isLawyer,
    lawyerId = lawyerId,
    isVerified = isVerified,
)

internal fun PostBriefDto.asModel() = PostSummary(
    id = id,
    title = title,
    excerpt = excerpt?.takeIf { it.isNotBlank() } ?: body?.take(EXCERPT_LENGTH)?.takeIf { it.isNotBlank() },
    tags = tags.filter { it.isNotBlank() },
    upvotes = upvotes,
    commentCount = commentCount,
    status = PostStatus.fromApi(status),
    createdAt = createdAt,
    author = author.asModel(),
    community = community?.takeIf { it.slug.isNotBlank() || it.title.isNotBlank() }
        ?.let { CommunityRef(slug = it.slug, title = it.title, tone = it.tone) },
    article = article?.asModel(),
    bestAnswer = bestAnswer?.takeIf { it.id > 0 && it.excerpt.isNotBlank() }?.let {
        BestAnswer(id = it.id, excerpt = it.excerpt, isLawyer = it.isLawyer, authorName = it.authorName)
    },
    myVote = myVote.coerceIn(-1, 1),
    isSaved = isSaved,
)

internal fun PostBriefDto.asDetail() = PostDetail(
    summary = asModel(),
    body = body.orEmpty(),
    isMine = isMine,
    disclaimer = disclaimer?.takeIf { it.isNotBlank() },
    comments = comments.map { it.asModel() },
)

internal fun CommentDto.asModel(): Comment = Comment(
    id = id,
    parentId = parentId,
    body = body,
    isDeleted = isDeleted,
    upvotes = upvotes,
    isBest = isBest,
    isLawyer = isLawyer,
    lawyerSpecialties = lawyer?.specialties.orEmpty(),
    createdAt = createdAt,
    author = author.asModel(),
    article = article?.asModel(),
    isMine = isMine,
    replies = replies.map { it.asModel() },
    replyCount = maxOf(replyCount, replies.size),
)

private const val EXCERPT_LENGTH = 180
