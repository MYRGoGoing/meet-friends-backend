<template>
  <div id="teamPage">
    <team-card-list :teamList="teamList"></team-card-list>
    <van-empty v-if="teamList?.length<1" description="数据为空"/>
    
    <!-- 创建队伍按钮 -->
    <div class="create-team-button">
      <van-button 
        type="primary" 
        icon="plus" 
        round 
        block 
        @click="toCreateTeam"
      >
        创建队伍
      </van-button>
    </div>
  </div>
</template>

<script setup>
import {useRouter} from "vue-router";
import TeamCardList from "../components/TeamCardList.vue";
import myAxios from "../plugins/myAxios.js";
import {ref} from "vue";
import {onMounted} from "vue";
import {showToast} from 'vant';

const router = useRouter();
const teamList = ref([]);

//跳转到创建队伍页
const toCreateTeam = () => {
  router.push({
    path: '/team/add'
  })
}

/**
 * 获取我创建的队伍列表
 * @returns {Promise<void>}
 */
const listTeam = async () => {
  const res = await myAxios.get("/team/list/my/create",{
    params: {
      pageNum: 1,
      status: null
    }
  });
  if(res?.code === 0){
    // 这些是用户创建的队伍，设置hasJoin为true
    teamList.value = res.data.map(team => ({
      ...team,
      hasJoin: true
    }));
  }else{
    showToast({
      type: "fail",
      message: "队伍加载失败"
    })
  }
}

onMounted( () => {
  listTeam();
})
</script>

<style scoped>
#teamPage {
  padding-bottom: 100px; /* 为底部按钮和导航栏留出空间 */
}

.create-team-button {
  position: fixed;
  bottom: 70px; /* 调整到导航栏上方 */
  left: 50%;
  transform: translateX(-50%);
  width: 90%;
  z-index: 999;
  padding: 0 16px;
  box-sizing: border-box;
}

/* 按钮阴影效果 */
.create-team-button :deep(.van-button) {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  height: 44px;
  font-size: 16px;
}
</style> 