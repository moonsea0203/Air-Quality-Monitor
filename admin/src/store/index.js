import { createStore } from 'vuex'

export default createStore({
  state: {
    maxPageNum: 10
  },
  getters: {
    maxPageNum: (state) => state.maxPageNum
  },
  mutations: {
    setMaxPageNum(state, num) {
      state.maxPageNum = num
    }
  },
  actions: {
    updateMaxPageNum({ commit }, num) {
      commit('setMaxPageNum', num)
    }
  }
})
