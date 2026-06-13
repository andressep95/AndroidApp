package com.example.androidapp.data.repository

import com.example.androidapp.data.local.dao.BranchDao
import com.example.androidapp.data.local.dao.OrganizationDao
import com.example.androidapp.domain.model.Branch
import com.example.androidapp.domain.model.Organization
import com.example.androidapp.domain.repository.OrganizationRepository

class OrganizationRepositoryImpl(
    private val organizationDao: OrganizationDao,
    private val branchDao: BranchDao,
) : OrganizationRepository {

    override suspend fun getOrganizationForBranch(branchId: Long): Pair<Organization, Branch>? {
        val branch = branchDao.findById(branchId) ?: return null
        val org = organizationDao.findById(branch.organizationId) ?: return null
        return Pair(org.toDomain(), branch.toDomain())
    }
}
