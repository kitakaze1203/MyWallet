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



    fun checkSubscribe() {
        viewModelScope.launch {
            val subscribeLabelId = dao.getSubscribeLabelId()
            val subscribes = dao.getCheckSubscribes()
            val now = Instant.now().toEpochMilli()

            subscribes.forEach { subscribe ->

                val transactions = mutableListOf<Transaction>()
                var nextPaymentDay = subscribe.nextPaymentDay
                var valid = true

                while (nextPaymentDay <= now) {

                    transactions.add(
                        Transaction(
                            amount = -subscribe.amount,
                            timestamp = nextPaymentDay,
                            labelId = subscribeLabelId
                        )
                    )

                    val newNextPaymentDay = setPaymentDay(
                        millis = nextPaymentDay,
                        baseMillis = subscribe.basePaymentDay,
                        cycle = subscribe.cycle,
                        value = subscribe.value
                    )

                    if (newNextPaymentDay <= nextPaymentDay) {
                        valid = false
                        break
                    }

                    nextPaymentDay = newNextPaymentDay
                }

                if (valid && transactions.isNotEmpty()) {
                    dao.insertSubscribeTransactions(
                        transactions = transactions,
                        subscribeId = subscribe.id,
                        nextPaymentDay = nextPaymentDay
                    )
                }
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