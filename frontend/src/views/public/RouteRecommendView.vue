<template>
  <section class="recommend-page">
    <div class="recommend-header">
      <div>
        <p class="eyebrow">AI 路线推荐</p>
        <h1>帮我规划仙人洞镇行程</h1>
      </div>
      <el-tag v-if="result?.aiEnhanced" type="success">AI 已增强说明</el-tag>
      <el-tag v-else-if="result" type="info">规则推荐结果</el-tag>
    </div>

    <div class="recommend-layout">
      <form class="recommend-panel" @submit.prevent="submit">
        <div class="recommend-field interest-field">
          <label>兴趣方向</label>
          <el-checkbox-group v-model="form.interests" class="choice-grid">
            <el-checkbox-button v-for="item in interestOptions" :key="item" :label="item" />
          </el-checkbox-group>
        </div>

        <div class="recommend-field duration-field">
          <label>游览时长</label>
          <el-radio-group v-model="form.duration" class="inline-choice">
            <el-radio-button v-for="item in durationOptions" :key="item" :label="item" />
          </el-radio-group>
        </div>

        <div class="recommend-field crowd-field">
          <label>同行人群</label>
          <el-select v-model="form.crowd" class="full-select" placeholder="选择同行人群">
            <el-option v-for="item in crowdOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </div>

        <div class="recommend-field season-field">
          <label>出行季节</label>
          <el-select v-model="form.season" class="full-select" placeholder="选择季节">
            <el-option v-for="item in seasonOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </div>

        <div class="recommend-field transport-field">
          <label>交通方式</label>
          <el-radio-group v-model="form.transport" class="inline-choice">
            <el-radio-button v-for="item in transportOptions" :key="item" :label="item" />
          </el-radio-group>
        </div>

        <div class="recommend-submit">
          <div>
            <strong>生成方案</strong>
            <span>按当前偏好生成下方路线建议</span>
          </div>
          <el-button type="primary" native-type="submit" :loading="loading">生成推荐</el-button>
        </div>
      </form>

      <div class="recommend-results">
        <el-skeleton v-if="loading" :rows="8" animated />
        <template v-else>
          <el-empty v-if="!result" description="选择偏好后生成路线推荐" />
          <el-empty v-else-if="!result.items.length" description="暂未匹配到路线推荐" />

          <el-alert v-if="result?.message" type="warning" :closable="false" :title="result.message" />

          <article v-for="item in result?.items || []" :key="item.routeId || item.name" class="recommend-card">
            <div class="recommend-card-head">
              <div>
                <el-tag size="small" :type="item.generated ? 'warning' : 'success'">
                  {{ item.generated ? '定制推荐' : '已有路线' }}
                </el-tag>
                <h2>{{ item.name }}</h2>
                <p>{{ item.recommendationText || item.summary }}</p>
              </div>
              <div class="score">
                <strong>{{ item.matchScore }}</strong>
                <span>匹配度</span>
              </div>
            </div>

            <div class="reason-list">
              <el-tag v-for="reason in item.matchReasons" :key="reason" effect="plain">{{ reason }}</el-tag>
            </div>

            <div class="stop-list">
              <div v-for="stop in item.resourceStops" :key="stop.resourceId" class="stop-item">
                <span>{{ stop.sort }}</span>
                <div>
                  <router-link :to="`/resources/${stop.resourceId}`">{{ stop.name }}</router-link>
                  <p>{{ stop.summary }}</p>
                  <small>{{ stop.culturalTags }}</small>
                </div>
              </div>
            </div>

            <div v-if="item.distanceTips.length" class="distance-list">
              <div v-for="tip in item.distanceTips" :key="`${tip.fromResourceId}-${tip.toResourceId}`">
                <strong>{{ tip.level }}</strong>
                <span>{{ formatDistance(tip.distanceKm) }} · {{ tip.tip }}</span>
              </div>
            </div>

            <el-button v-if="item.routeId" type="primary" plain @click="$router.push(`/routes/${item.routeId}`)">
              查看路线详情
            </el-button>
          </article>
        </template>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publicRouteRecommendations } from '@/api/public'
import type { RouteRecommendRequest, RouteRecommendResponse } from '@/types'

const interestOptions = ['自然风光', '满族文化', '民族团结', '亲子乡村', '非遗体验', '研学教育']
const durationOptions = ['半天', '1天', '2天1晚']
const crowdOptions = ['亲子家庭', '学生团队', '自驾游客', '文化游客', '摄影游客']
const seasonOptions = ['春季', '夏季', '秋季', '冬季', '全年']
const transportOptions = ['自驾', '公交/客运', '步行慢游', '团队大巴']

const form = reactive<RouteRecommendRequest>({
  interests: ['自然风光', '亲子乡村'],
  duration: '1天',
  crowd: '亲子家庭',
  season: '夏季',
  transport: '自驾'
})
const loading = ref(false)
const result = ref<RouteRecommendResponse>()

function formatDistance(distanceKm?: number) {
  return typeof distanceKm === 'number' ? `${distanceKm}km` : '距离未知'
}

async function submit() {
  if (!form.interests.length) {
    ElMessage.warning('请选择至少一个兴趣方向')
    return
  }
  loading.value = true
  try {
    result.value = await publicRouteRecommendations({ ...form, interests: [...form.interests] })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.recommend-page {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px 24px 56px;
}

.recommend-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #2473e6;
  font-weight: 700;
}

.recommend-header h1 {
  margin: 0;
  color: #1f2937;
  font-size: 28px;
  line-height: 1.25;
}

.recommend-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

.recommend-panel {
  display: grid;
  grid-template-columns: repeat(12, minmax(0, 1fr));
  grid-template-areas:
    "interest interest interest interest duration duration crowd crowd season season submit submit"
    "transport transport transport transport transport transport transport transport transport transport submit submit";
  gap: 12px;
  align-items: stretch;
  padding: 18px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
  overflow: visible;
}

.recommend-field {
  min-width: 0;
  display: grid;
  align-content: start;
  gap: 8px;
  padding: 14px;
  border: 1px solid #e7edf6;
  border-radius: 8px;
  background: #fbfdff;
}

.interest-field { grid-area: interest; }
.duration-field { grid-area: duration; }
.crowd-field { grid-area: crowd; }
.season-field { grid-area: season; }
.transport-field { grid-area: transport; }

.recommend-panel label {
  color: #1f2937;
  font-weight: 700;
}

.choice-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.choice-grid :deep(.el-checkbox-button__inner),
.inline-choice :deep(.el-radio-button__inner) {
  width: 100%;
  border-radius: 6px;
  white-space: normal;
  line-height: 1.3;
}

.choice-grid :deep(.el-checkbox-button),
.inline-choice :deep(.el-radio-button) {
  width: 100%;
}

.inline-choice {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.interest-field .choice-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.transport-field .inline-choice {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.recommend-submit {
  grid-area: submit;
  min-width: 0;
  display: grid;
  align-content: center;
  gap: 14px;
  padding: 14px;
  border: 1px solid #e7edf6;
  border-radius: 8px;
  background: #fbfdff;
}

.recommend-submit strong {
  display: block;
  color: #1f2937;
  font-size: 18px;
  line-height: 1.25;
}

.recommend-submit span {
  display: block;
  margin-top: 6px;
  color: #667085;
  font-size: 13px;
  line-height: 1.45;
}

.recommend-submit .el-button {
  width: 100%;
  height: 46px;
  min-height: 46px;
  font-weight: 700;
}

.recommend-results {
  display: grid;
  gap: 14px;
  min-width: 0;
}

.recommend-card {
  display: grid;
  gap: 16px;
  padding: 18px;
  border: 1px solid #e4ebf5;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 22px rgba(15, 23, 42, .05);
}

.recommend-card-head {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 84px;
  gap: 16px;
  align-items: start;
}

.recommend-card h2 {
  margin: 10px 0 8px;
  color: #1f2937;
  font-size: 22px;
  line-height: 1.3;
}

.recommend-card p {
  margin: 0;
  color: #667085;
  line-height: 1.7;
}

.score {
  min-height: 76px;
  display: grid;
  place-items: center;
  align-content: center;
  border-radius: 8px;
  color: #1f6edb;
  background: #edf5ff;
}

.score strong {
  font-size: 26px;
  line-height: 1;
}

.score span {
  margin-top: 6px;
  font-size: 13px;
}

.reason-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.stop-list {
  display: grid;
  gap: 10px;
}

.stop-item {
  display: grid;
  grid-template-columns: 34px minmax(0, 1fr);
  gap: 12px;
  padding: 12px;
  border: 1px solid #edf1f7;
  border-radius: 8px;
  background: #f8fbff;
}

.stop-item > span {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  background: #2473e6;
  font-weight: 700;
}

.stop-item a {
  color: #1f6edb;
  font-weight: 700;
}

.stop-item small {
  display: block;
  margin-top: 6px;
  color: #8a94a3;
  line-height: 1.5;
}

.distance-list {
  display: grid;
  gap: 8px;
}

.distance-list div {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  background: #fff8ea;
  color: #5f4b1d;
}

.distance-list strong {
  color: #bd6b00;
}

@media (max-width: 900px) {
  .recommend-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .recommend-layout {
    grid-template-columns: 1fr;
  }

  .recommend-panel {
    grid-template-columns: 1fr;
    grid-template-areas:
      "interest"
      "duration"
      "crowd"
      "season"
      "transport"
      "submit";
  }

  .interest-field .choice-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .transport-field .inline-choice {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .recommend-submit .el-button {
    width: 100%;
    min-height: 52px;
  }

  .recommend-card-head {
    grid-template-columns: 1fr;
  }

  .score {
    width: 100%;
    min-height: 64px;
  }
}
</style>
