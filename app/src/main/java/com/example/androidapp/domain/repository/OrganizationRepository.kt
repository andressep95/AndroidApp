package com.example.androidapp.domain.repository

import com.example.androidapp.domain.model.Branch
import com.example.androidapp.domain.model.Organization

interface OrganizationRepository {
    suspend fun getOrganizationForBranch(branchId: Long): Pair<Organization, Branch>?
}
