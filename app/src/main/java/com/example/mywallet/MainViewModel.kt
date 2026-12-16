package com.example.mywallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mywallet.data.Subscribe
import com.example.mywallet.data.Transaction
import com.example.mywallet.data.TransactionDao
import com.example.mywallet.module.setPaymentDay
import kotlinx.coroutines.launch
import java.time.Instant

class MainViewModel(
    private val dao: TransactionDao
) : ViewModel() {



    fun checkSubscribe(){
        viewModelScope.launch {
            val subscribeLabelId = dao.getSubscribeLabelId()
            val subscribes = dao.getCheckSubscribes()
            val now = Instant.now().toEpochMilli()
            subscribes.forEach {
                while(it.nextPaymentDay <= now){
                    dao.insertTransaction(
                        Transaction(
                            amount = -it.amount,
                            timestamp = it.nextPaymentDay,
                            labelId = subscribeLabelId
                        )
                    )

                    it.nextPaymentDay = setPaymentDay(
                        millis = it.nextPaymentDay,
                        baseMillis = it.basePaymentDay,
                        cycle = it.cycle,
                        value = it.value)
                }
                setNextPaymentDay(it)
            }
        }
    }

    fun setNextPaymentDay(subscribe: Subscribe){
        viewModelScope.launch {
            dao.setNextPaymentDay(
                id = subscribe.id,
                nextDay = subscribe.nextPaymentDay)
        }
    }
}