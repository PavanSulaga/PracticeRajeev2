package com.example.practicerajeev2

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
class MainViewModel : ViewModel() {

    private val _countries = MutableLiveData<List<CountryItem>>()
    val countries: LiveData<List<CountryItem>> = _countries

    init {
        loadDummyData()
    }

    private fun loadDummyData() {

        fun p() = listOf(0.15f, 0.35f, 0.55f, 0.75f, 0.9f).random()

        val usaStates = listOf(
            StateItem("Texas", "Austin", p()),
            StateItem("California", "Sacramento", p()),
            StateItem("New York", "Albany", p()),
            StateItem("Florida", "Tallahassee", p())
        )

        val indiaStates = listOf(
            StateItem("Andhra Pradesh", "Amaravati", p()),
            StateItem("Telangana", "Hyderabad", p()),
            StateItem("Karnataka", "Bengaluru", p()),
            StateItem("Maharashtra", "Mumbai", p())
        )

        val australiaStates = listOf(
            StateItem("New South Wales", "Sydney", p()),
            StateItem("Victoria", "Melbourne", p()),
            StateItem("Queensland", "Brisbane", p())
        )

        val list = listOf(
            CountryItem("United States", usaStates),
            CountryItem("India", indiaStates),
            CountryItem("Australia", australiaStates)
        )

        _countries.value = list
    }

    fun toggleExpand(position: Int) {
        val currentList = _countries.value ?: return
        val newList = currentList.mapIndexed { index, item ->
            if (index == position) {
                item.copy(isExpanded = !item.isExpanded)
            } else {
                item
            }
        }
        _countries.value = newList
    }
}
