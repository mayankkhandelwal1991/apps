package com.mayank.docsafe.data

import com.mayank.docsafe.data.db.DocDao
import com.mayank.docsafe.data.db.DocEntity
import com.mayank.docsafe.data.db.PhotoEntity
import com.mayank.docsafe.domain.Category
import com.mayank.docsafe.domain.Doc
import com.mayank.docsafe.domain.Photo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class DocRepository(private val dao: DocDao, private val photos: PhotoStore) {
    val docs: Flow<List<Doc>> = dao.observeDocs().map { l -> l.mapNotNull { it.toDomain() } }
    val photoRows: Flow<List<Photo>> = dao.observePhotos().map { l -> l.map { Photo(it.id, it.docId, it.file, it.position) } }
    val docCount: Flow<Int> = dao.observeDocCount()

    suspend fun doc(id: Long) = dao.doc(id)?.toDomain()
    suspend fun saveDoc(d: Doc): Long = dao.upsertDoc(d.toEntity()).let { if (it == -1L) d.id else it }
    suspend fun setExpiry(id: Long, day: LocalDate?) = dao.setExpiry(id, day?.toEpochDay())

    suspend fun deleteDoc(id: Long) {
        val files = dao.photosOf(id).map { it.file }
        dao.deleteDoc(id)
        photos.delete(files)
    }

    suspend fun addPhoto(docId: Long, file: String) {
        val next = (dao.photosOf(docId).maxOfOrNull { it.position } ?: -1) + 1
        dao.insertPhoto(PhotoEntity(0, docId, file, next))
    }

    suspend fun deletePhoto(p: Photo) { dao.deletePhoto(p.id); photos.delete(listOf(p.file)) }

    suspend fun snapshot() = dao.docs().mapNotNull { it.toDomain() }

    suspend fun replaceAll(l: List<Doc>) {
        dao.replaceAll(l.map { it.copy(id = 0).toEntity() })
        photos.keepOnly(dao.allPhotoFiles())
    }

    /** Deletes photo files left behind without a database row. */
    suspend fun tidyPhotos() = photos.keepOnly(dao.allPhotoFiles())

    companion object {
        fun DocEntity.toDomain() = Category.fromCode(category)?.let {
            Doc(id, title, it, owner, number, expiryEpochDay?.let(LocalDate::ofEpochDay), remindDays, note, LocalDate.ofEpochDay(createdEpochDay))
        }
        fun Doc.toEntity() = DocEntity(id, title, category.code, owner, number, expiry?.toEpochDay(), remindDays, note, created.toEpochDay())
    }
}
