package com.example.androidapp

import android.app.Application
import com.example.androidapp.data.auth.LocalAuthRepositoryImpl
import com.example.androidapp.data.auth.SessionStore
import com.example.androidapp.data.local.db.AppDatabase
import com.example.androidapp.data.printer.PrinterService
import com.example.androidapp.data.printer.TuuHaulmerPrinterImpl
import com.example.androidapp.data.repository.OrganizationRepositoryImpl
import com.example.androidapp.data.repository.ParkingRepositoryImpl
import com.example.androidapp.data.repository.ShiftRepositoryImpl
import com.example.androidapp.domain.repository.AuthRepository
import com.example.androidapp.domain.repository.OrganizationRepository
import com.example.androidapp.domain.repository.ParkingRepository
import com.example.androidapp.domain.repository.ShiftRepository

class App : Application() {

    val repository: ParkingRepository by lazy {
        val db = AppDatabase.getInstance(this)
        ParkingRepositoryImpl(db.vehicleDao(), db.operationDao())
    }

    val authRepository: AuthRepository by lazy {
        val db = AppDatabase.getInstance(this)
        LocalAuthRepositoryImpl(db.userDao(), SessionStore(this))
    }

    val shiftRepository: ShiftRepository by lazy {
        val db = AppDatabase.getInstance(this)
        ShiftRepositoryImpl(db.shiftDao(), db.operationDao())
    }

    val organizationRepository: OrganizationRepository by lazy {
        val db = AppDatabase.getInstance(this)
        OrganizationRepositoryImpl(db.organizationDao(), db.branchDao())
    }

    val printerService: PrinterService by lazy {
        TuuHaulmerPrinterImpl()
    }
}
