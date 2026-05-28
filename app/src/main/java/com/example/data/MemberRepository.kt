package com.example.data

import kotlinx.coroutines.flow.Flow

class MemberRepository(private val memberDao: MemberDao) {
    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()

    fun getMemberById(id: Int): Flow<Member?> = memberDao.getMemberById(id)

    suspend fun getMemberByPhone(phone: String): Member? = memberDao.getMemberByPhone(phone)

    suspend fun insertMember(member: Member): Long = memberDao.insertMember(member)

    suspend fun deleteMember(member: Member) = memberDao.deleteMember(member)
}
