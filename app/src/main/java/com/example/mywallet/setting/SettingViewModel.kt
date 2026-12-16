package com.example.mywallet.setting


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mywallet.data.Cycle
import com.example.mywallet.data.Label
import com.example.mywallet.data.Subscribe
import com.example.mywallet.data.TransactionDao
import com.example.mywallet.module.setPaymentDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingViewModel(
    private val dao: TransactionDao
) : ViewModel() {

    val labels: StateFlow<List<Label>> = dao.getAllLabels()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val subscribes: StateFlow<List<Subscribe>> = dao.getSubscribes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addLabel(name: String){
        viewModelScope.launch{
            dao.insertLabel(
                Label(
                    labelName = name
                )
            )
        }
    }

    fun deleteLabel(label: Label){
        viewModelScope.launch{
            dao.deleteTransactionLabel(
                labelId = label.id
            )
            dao.deleteLabel(
                label = label
            )
        }
    }

    /**
     * 支出デフォルトを割り当てる関数
     *
     * 一つをデフォルトに設定すると他のラベルはデフォルトから外れるようになっている
     *
     * @target 0にするとGrossDefaultが　1にするとExpanseDefaultがtrueになる
     *
     * @labelName 対象のlabelName
     */
    fun setDefault(target: Int, labelName: String){
        viewModelScope.launch {
            if(target == 0) dao.setGrossDefault(labelName)
            else dao.setExpenseDefault(labelName)
        }
    }

    /**
     * 支出デフォルトを解除する関数
     *
     * 別にデフォルトがなくてもいいのでfalseになるだけ
     *
     * @target 0にするとGrossDefaultが　1にするとExpanseDefaultがfalseになる
     *
     * @labelName 対象のlabelName
     */
    fun clearDefault(target:Int, labelName: String){
        viewModelScope.launch {
            if(target == 0) dao.clearGrossDefault(labelName)
            else dao.clearExpenseDefault(labelName)
        }
    }

    fun addSubscribe(baseDate: Long, name: String, amount:Long, cycle: Cycle, value:Long){
        viewModelScope.launch {
            dao.insertSubscribe(Subscribe(
                basePaymentDay = baseDate,
                nextPaymentDay = setPaymentDay(
                    millis = baseDate,
                    baseMillis = baseDate,
                    cycle = cycle,
                    value = value),
                name = name,
                amount = amount,
                cycle = cycle,
                value = value))
        }
    }

    fun deleteSubscribe(subscribe: Subscribe){
        viewModelScope.launch {
            dao.deleteSubscribe(subscribe)
        }
    }

    fun setNextPaymentDay(subscribe: Subscribe){
        viewModelScope.launch {
            dao.setNextPaymentDay(
                id = subscribe.id,
                nextDay = setPaymentDay(
                    millis = subscribe.nextPaymentDay,
                    baseMillis = subscribe.basePaymentDay,
                    cycle = subscribe.cycle,
                    value = subscribe.value))
        }
    }

}