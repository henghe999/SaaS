<template>
  <div class="marketing-layout">
    <section class="marketing-hero">
      <div class="hero-copy">
        <div>
          <h3>营销中心</h3>
          <p>围绕优惠券、促销活动和会员发券形成一条可执行的运营工作台，兼顾效果观察、日常配置和状态维护。</p>
        </div>
        <div class="hero-actions">
          <el-button type="primary" @click="openCouponDialog()">新建券模板</el-button>
          <el-button type="success" plain @click="openPromotionDialog()">新建促销活动</el-button>
        </div>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>优惠券模板</span>
          <strong>{{ filteredCouponTemplates.length }}</strong>
          <small>启用中 {{ enabledCouponCount }}</small>
        </article>
        <article class="hero-card">
          <span>促销活动</span>
          <strong>{{ filteredPromotions.length }}</strong>
          <small>进行中 {{ activePromotionCount }}</small>
        </article>
        <article class="hero-card">
          <span>会员领券</span>
          <strong>{{ memberCoupons.length }}</strong>
          <small>{{ selectedMember ? selectedMember.memberName : "选择会员后查看" }}</small>
        </article>
        <article class="hero-card">
          <span>优惠让利</span>
          <strong>¥ {{ overview.discountAmount.toFixed(2) }}</strong>
          <small>平均客单 ¥ {{ overview.averageOrderAmount.toFixed(2) }}</small>
        </article>
      </div>
      <div v-if="expiringCouponTemplates.length || endingPromotions.length" class="alert-strip">
        <article v-if="expiringCouponTemplates.length" class="alert-card">
          <span>券模板临期提醒</span>
          <strong>{{ expiringCouponTemplates.length }} 个</strong>
          <small>{{ expiringCouponTemplates.map((item) => item.templateName).join(" / ") }}</small>
        </article>
        <article v-if="endingPromotions.length" class="alert-card">
          <span>活动即将结束</span>
          <strong>{{ endingPromotions.length }} 个</strong>
          <small>{{ endingPromotions.map((item) => item.promotionName).join(" / ") }}</small>
        </article>
      </div>
    </section>

    <section class="marketing-grid marketing-grid--summary">
      <section class="marketing-panel">
        <div class="panel-head">
          <div>
            <h4>运营概况</h4>
            <p>快速判断当前营销投放覆盖面和活跃会员规模。</p>
          </div>
        </div>
        <div class="analysis-cards">
          <article class="analysis-card">
            <span>订单总数</span>
            <strong>{{ overview.orderCount }}</strong>
            <small>销售额 ¥ {{ overview.salesAmount.toFixed(2) }}</small>
          </article>
          <article class="analysis-card">
            <span>活跃会员</span>
            <strong>{{ memberAnalysis.activeMemberCount }}</strong>
            <small>会员总数 {{ memberAnalysis.memberCount }}</small>
          </article>
          <article class="analysis-card">
            <span>会员储值</span>
            <strong>¥ {{ memberAnalysis.totalBalance.toFixed(2) }}</strong>
            <small>平均积分 {{ memberAnalysis.averagePoints.toFixed(1) }}</small>
          </article>
        </div>
      </section>

      <section class="marketing-panel">
        <div class="panel-head">
          <div>
            <h4>活动时间线</h4>
            <p>聚焦最近活动节奏，帮助门店安排发券和促销窗口。</p>
          </div>
        </div>
        <div v-if="promotionTimeline.length === 0" class="empty-box">暂无促销活动，可先创建首个活动。</div>
        <div v-else class="timeline-list">
          <article v-for="item in promotionTimeline" :key="item.id" class="timeline-item">
            <div>
              <strong>{{ item.promotionName }}</strong>
              <span>{{ formatRange(item.startTime, item.endTime) }}</span>
            </div>
            <el-tag :type="promotionTagType(item)">{{ promotionStatusText(item) }}</el-tag>
          </article>
        </div>
      </section>
    </section>

    <section class="marketing-panel">
      <div class="panel-head">
        <div>
          <h4>批量发券</h4>
          <p>选择一个券模板并批量选中会员，可快速完成多会员发券。</p>
        </div>
      </div>
      <div class="batch-shortcuts">
        <el-tag class="shortcut-tag" effect="plain" @click="applyBatchGroup('all')">全部会员</el-tag>
        <el-tag class="shortcut-tag" effect="plain" @click="applyBatchGroup('high-points')">高积分会员</el-tag>
        <el-tag class="shortcut-tag" effect="plain" @click="applyBatchGroup('has-balance')">储值会员</el-tag>
        <el-tag class="shortcut-tag" effect="plain" @click="applyBatchGroup('new-member')">新会员</el-tag>
        <el-tag class="shortcut-tag" effect="plain" @click="applyBatchGroup('high-balance')">高余额会员</el-tag>
      </div>
      <div class="batch-grid">
        <el-select v-model="batchTemplateId" placeholder="选择券模板">
          <el-option
            v-for="template in couponTemplates.filter((item) => item.status === 1)"
            :key="template.id"
            :label="`${template.templateName} / 满${Number(template.thresholdAmount ?? 0).toFixed(0)}减${Number(template.discountAmount ?? 0).toFixed(0)}`"
            :value="template.id"
          />
        </el-select>
        <el-select v-model="batchMemberIds" multiple filterable collapse-tags collapse-tags-tooltip placeholder="选择多个会员">
          <el-option
            v-for="member in members"
            :key="member.id"
            :label="`${member.memberName} / ${member.phone}`"
            :value="member.id"
          />
        </el-select>
        <el-button type="primary" :loading="batchIssuing" @click="handleBatchIssueCoupon">批量发券</el-button>
      </div>
      <div class="batch-summary">
        <span>当前分组：{{ batchGroupLabel }}</span>
        <span>已选会员：{{ batchMemberIds.length }} 人</span>
      </div>
    </section>

    <section class="marketing-panel">
      <div class="panel-head">
        <div>
          <h4>优惠券管理</h4>
          <p>查看模板库存、状态和门槛，并可直接向会员发券或维护模板。</p>
        </div>
        <div class="panel-head__actions panel-head__actions--wide">
          <el-select v-model="couponStatusFilter" placeholder="筛选券状态">
            <el-option label="全部模板" :value="-1" />
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
          <el-select v-model="selectedMemberId" clearable filterable placeholder="选择会员以查看领券并发券">
            <el-option
              v-for="member in members"
              :key="member.id"
              :label="`${member.memberName} / ${member.phone}`"
              :value="member.id"
            />
          </el-select>
        </div>
      </div>

      <div v-if="selectedMember" class="member-banner">
        <span>当前会员：{{ selectedMember.memberName }}</span>
        <span>手机号：{{ selectedMember.phone }}</span>
        <span>余额：¥ {{ selectedMember.balance.toFixed(2) }}</span>
        <span>积分：{{ selectedMember.points }}</span>
      </div>

      <el-table v-loading="loadingCoupons" :data="filteredCouponTemplates" stripe row-key="id">
        <el-table-column prop="templateName" label="模板名称" min-width="180" />
        <el-table-column label="类型" min-width="120">
          <template #default="{ row }">{{ couponTypeText(row.couponType) }}</template>
        </el-table-column>
        <el-table-column label="门槛" min-width="120">
          <template #default="{ row }">¥ {{ Number(row.thresholdAmount ?? 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="优惠值" min-width="120">
          <template #default="{ row }">¥ {{ Number(row.discountAmount ?? 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="库存" min-width="120">
          <template #default="{ row }">{{ row.issuedCount }}/{{ row.totalCount }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? "启用" : "停用" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="到期时间" min-width="180">
          <template #default="{ row }">{{ formatDateTime(row.expireTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              text
              :disabled="!selectedMemberId || row.status !== 1"
              :loading="issuingTemplateId === row.id"
              @click="handleIssueCoupon(row.id)"
            >
              发券
            </el-button>
            <el-button text @click="openCouponDialog(row)">编辑</el-button>
            <el-button text @click="duplicateCouponTemplate(row)">复制</el-button>
            <el-button text @click="toggleCouponStatus(row)">
              {{ row.status === 1 ? "停用" : "启用" }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="marketing-grid">
      <section class="marketing-panel">
        <div class="panel-head">
          <div>
            <h4>会员已领优惠券</h4>
            <p>选择会员后可看到可用券状态与有效期。</p>
          </div>
        </div>
        <div v-if="!selectedMember" class="empty-box">选择会员后展示已领取优惠券。</div>
        <div v-else-if="!loadingMemberCoupons && memberCoupons.length === 0" class="empty-box">
          该会员暂无优惠券，可从优惠券模板中发放。
        </div>
        <el-table v-else v-loading="loadingMemberCoupons" :data="memberCoupons" stripe row-key="couponId">
          <el-table-column prop="templateName" label="模板" min-width="160" />
          <el-table-column label="门槛" min-width="110">
            <template #default="{ row }">¥ {{ Number(row.thresholdAmount ?? 0).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="优惠" min-width="110">
            <template #default="{ row }">¥ {{ Number(row.discountAmount ?? 0).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="状态" min-width="110">
            <template #default="{ row }">{{ couponStatusText(row.status) }}</template>
          </el-table-column>
          <el-table-column label="到期时间" min-width="180">
            <template #default="{ row }">{{ formatDateTime(row.expireTime) }}</template>
          </el-table-column>
        </el-table>
      </section>

      <section class="marketing-panel">
        <div class="panel-head">
          <div>
            <h4>促销活动配置</h4>
            <p>显示当前促销策略，便于核对活动档期、折扣力度和启停状态。</p>
          </div>
          <div class="panel-head__actions panel-head__actions--wide">
            <el-select v-model="promotionStatusFilter" placeholder="筛选活动状态">
              <el-option label="全部活动" value="all" />
              <el-option label="进行中" value="running" />
              <el-option label="未开始" value="pending" />
              <el-option label="已结束" value="ended" />
              <el-option label="停用" value="disabled" />
            </el-select>
            <el-button type="success" plain @click="openPromotionDialog()">新增活动</el-button>
          </div>
        </div>
        <el-table v-loading="loadingPromotions" :data="filteredPromotions" stripe row-key="id">
          <el-table-column prop="promotionName" label="活动名称" min-width="170" />
          <el-table-column label="类型" min-width="110">
            <template #default="{ row }">{{ promotionTypeText(row.promotionType) }}</template>
          </el-table-column>
          <el-table-column label="优惠值" min-width="120">
            <template #default="{ row }">{{ promotionValueText(row.promotionType, row.discountValue) }}</template>
          </el-table-column>
          <el-table-column label="活动时间" min-width="220">
            <template #default="{ row }">{{ formatRange(row.startTime, row.endTime) }}</template>
          </el-table-column>
          <el-table-column label="适用对象" min-width="120">
            <template #default="{ row }">
              <el-tag :type="row.memberOnly === 1 ? 'warning' : 'success'">
                {{ promotionAudienceText(row.memberOnly) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" min-width="110">
            <template #default="{ row }">
              <el-tag :type="promotionTagType(row)">{{ promotionStatusText(row) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="230" fixed="right">
            <template #default="{ row }">
              <el-button text @click="openPromotionDialog(row)">编辑</el-button>
              <el-button text @click="duplicatePromotion(row)">复制</el-button>
              <el-button text @click="togglePromotionStatus(row)">
                {{ row.status === 1 ? "停用" : "启用" }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </section>

    <el-dialog v-model="couponDialogVisible" :title="editingCouponId ? '编辑券模板' : '新建券模板'" width="560px">
      <el-form ref="couponFormRef" :model="couponForm" :rules="couponRules" label-position="top">
        <el-form-item label="模板名称" prop="templateName">
          <el-input v-model="couponForm.templateName" placeholder="例如：会员满 100 减 20" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="券类型" prop="couponType">
            <el-select v-model="couponForm.couponType">
              <el-option label="满减券" :value="1" />
              <el-option label="立减券" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="模板状态" prop="status">
            <el-select v-model="couponForm.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="门槛金额" prop="thresholdAmount">
            <el-input-number v-model="couponForm.thresholdAmount" :min="0" :step="10" :precision="2" />
          </el-form-item>
          <el-form-item label="优惠金额" prop="discountAmount">
            <el-input-number v-model="couponForm.discountAmount" :min="0.01" :step="1" :precision="2" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="总库存" prop="totalCount">
            <el-input-number v-model="couponForm.totalCount" :min="1" :step="10" />
          </el-form-item>
          <el-form-item label="到期时间" prop="expireTime">
            <el-date-picker
              v-model="couponForm.expireTime"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="选择到期时间"
            />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="couponDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingCoupon" @click="submitCouponTemplate">
          {{ editingCouponId ? "保存修改" : "保存模板" }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="promotionDialogVisible" :title="editingPromotionId ? '编辑促销活动' : '新建促销活动'" width="560px">
      <el-form ref="promotionFormRef" :model="promotionForm" :rules="promotionRules" label-position="top">
        <el-form-item label="活动名称" prop="promotionName">
          <el-input v-model="promotionForm.promotionName" placeholder="例如：周末全场 8 折" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="活动类型" prop="promotionType">
            <el-select v-model="promotionForm.promotionType">
              <el-option label="折扣" :value="1" />
              <el-option label="立减" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="活动状态" prop="status">
            <el-select v-model="promotionForm.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="适用对象" prop="memberOnly">
          <el-segmented v-model="promotionForm.memberOnly" :options="promotionAudienceOptions" block />
          <small class="form-tip">选择“仅会员”后，未识别会员的 POS 订单不会享受该促销。</small>
        </el-form-item>
        <el-form-item :label="promotionForm.promotionType === 1 ? '折扣系数' : '立减金额'" prop="discountValue">
          <el-input-number
            v-model="promotionForm.discountValue"
            :min="promotionForm.promotionType === 1 ? 0.1 : 0.01"
            :max="promotionForm.promotionType === 1 ? 0.99 : 999999"
            :step="promotionForm.promotionType === 1 ? 0.05 : 1"
            :precision="2"
          />
          <small class="form-tip">
            {{ promotionForm.promotionType === 1 ? "示例：0.80 表示 8 折。" : "输入每单直接减免金额。" }}
          </small>
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="promotionForm.startTime"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="选择开始时间"
            />
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="promotionForm.endTime"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="选择结束时间"
            />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="promotionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPromotion" @click="submitPromotion">
          {{ editingPromotionId ? "保存修改" : "保存活动" }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import {
  createCouponTemplate,
  createPromotion,
  fetchCouponTemplates,
  fetchMemberCoupons,
  fetchMembers,
  fetchMerchantMemberAnalysis,
  fetchMerchantOverview,
  fetchPromotions,
  issueCoupon,
  updateCouponTemplate,
  updatePromotion
} from "../api/cloudpos";

interface CouponTemplateItem {
  id: number;
  templateName: string;
  couponType: number;
  thresholdAmount: number;
  discountAmount: number;
  totalCount: number;
  issuedCount: number;
  status: number;
  expireTime?: string | null;
}

interface MemberItem {
  id: number;
  memberName: string;
  phone: string;
  balance: number;
  points: number;
}

interface MemberCouponItem {
  couponId: number;
  templateName: string;
  thresholdAmount: number;
  discountAmount: number;
  status: number;
  expireTime?: string | null;
}

interface PromotionItem {
  id: number;
  promotionName: string;
  promotionType: number;
  discountValue: number;
  startTime?: string | null;
  endTime?: string | null;
  status: number;
  memberOnly: number;
}

const couponTemplates = ref<CouponTemplateItem[]>([]);
const promotions = ref<PromotionItem[]>([]);
const members = ref<MemberItem[]>([]);
const memberCoupons = ref<MemberCouponItem[]>([]);
const selectedMemberId = ref<number | null>(null);
const couponStatusFilter = ref(-1);
const promotionStatusFilter = ref("all");
const batchTemplateId = ref<number | null>(null);
const batchMemberIds = ref<number[]>([]);
const batchGroup = ref("custom");
const issuingTemplateId = ref<number | null>(null);
const batchIssuing = ref(false);
const loadingCoupons = ref(false);
const loadingPromotions = ref(false);
const loadingMemberCoupons = ref(false);
const couponDialogVisible = ref(false);
const promotionDialogVisible = ref(false);
const savingCoupon = ref(false);
const savingPromotion = ref(false);
const editingCouponId = ref<number | null>(null);
const editingPromotionId = ref<number | null>(null);
const couponFormRef = ref<FormInstance>();
const promotionFormRef = ref<FormInstance>();
const promotionAudienceOptions = [
  { label: "全部顾客", value: 0 },
  { label: "仅会员", value: 1 }
];

const overview = ref({
  orderCount: 0,
  salesAmount: 0,
  discountAmount: 0,
  averageOrderAmount: 0
});
const memberAnalysis = ref({
  memberCount: 0,
  activeMemberCount: 0,
  totalBalance: 0,
  averagePoints: 0
});

const couponForm = ref(createCouponFormState());
const promotionForm = ref(createPromotionFormState());

const couponRules: FormRules = {
  templateName: [{ required: true, message: "请输入模板名称", trigger: "blur" }],
  couponType: [{ required: true, message: "请选择券类型", trigger: "change" }],
  thresholdAmount: [{ required: true, message: "请输入门槛金额", trigger: "change" }],
  discountAmount: [{ required: true, message: "请输入优惠金额", trigger: "change" }],
  totalCount: [{ required: true, message: "请输入总库存", trigger: "change" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }],
  expireTime: [{ required: true, message: "请选择到期时间", trigger: "change" }]
};

const promotionRules: FormRules = {
  promotionName: [{ required: true, message: "请输入活动名称", trigger: "blur" }],
  promotionType: [{ required: true, message: "请选择活动类型", trigger: "change" }],
  discountValue: [{ required: true, message: "请输入优惠值", trigger: "change" }],
  startTime: [{ required: true, message: "请选择开始时间", trigger: "change" }],
  endTime: [{ required: true, message: "请选择结束时间", trigger: "change" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }],
  memberOnly: [{ required: true, message: "请选择适用对象", trigger: "change" }]
};

const selectedMember = computed(() => members.value.find((item) => item.id === selectedMemberId.value) ?? null);
const batchGroupLabel = computed(() => {
  if (batchGroup.value === "all") {
    return "全部会员";
  }
  if (batchGroup.value === "high-points") {
    return "高积分会员";
  }
  if (batchGroup.value === "has-balance") {
    return "储值会员";
  }
  if (batchGroup.value === "new-member") {
    return "新会员";
  }
  if (batchGroup.value === "high-balance") {
    return "高余额会员";
  }
  return "自定义";
});
const enabledCouponCount = computed(() => couponTemplates.value.filter((item) => item.status === 1).length);
const activePromotionCount = computed(() => promotions.value.filter((item) => promotionStatusText(item) === "进行中").length);
const promotionTimeline = computed(() =>
  [...promotions.value]
    .sort((first, second) => new Date(first.startTime ?? 0).getTime() - new Date(second.startTime ?? 0).getTime())
    .slice(0, 5)
);
const expiringCouponTemplates = computed(() =>
  couponTemplates.value.filter((item) => {
    if (!item.expireTime || item.status !== 1) {
      return false;
    }
    return remainingDays(item.expireTime) <= 3 && remainingDays(item.expireTime) >= 0;
  })
);
const endingPromotions = computed(() =>
  promotions.value.filter((item) => {
    if (!item.endTime || item.status !== 1) {
      return false;
    }
    return remainingDays(item.endTime) <= 3 && remainingDays(item.endTime) >= 0;
  })
);
const filteredCouponTemplates = computed(() =>
  couponTemplates.value.filter((item) => couponStatusFilter.value === -1 || item.status === couponStatusFilter.value)
);
const filteredPromotions = computed(() =>
  promotions.value.filter((item) => {
    if (promotionStatusFilter.value === "all") {
      return true;
    }
    if (promotionStatusFilter.value === "disabled") {
      return item.status !== 1;
    }
    if (promotionStatusFilter.value === "running") {
      return promotionStatusText(item) === "进行中";
    }
    if (promotionStatusFilter.value === "pending") {
      return promotionStatusText(item) === "未开始";
    }
    if (promotionStatusFilter.value === "ended") {
      return promotionStatusText(item) === "已结束";
    }
    return true;
  })
);

onMounted(async () => {
  await Promise.all([loadCouponTemplates(), loadPromotions(), loadMembers(), loadAnalysis()]);
});

watch(selectedMemberId, async (memberId) => {
  memberCoupons.value = [];
  if (!memberId) {
    return;
  }
  loadingMemberCoupons.value = true;
  try {
    const data = await fetchMemberCoupons(memberId);
    memberCoupons.value = normalizeMemberCoupons(data);
  } catch {
    memberCoupons.value = [];
  } finally {
    loadingMemberCoupons.value = false;
  }
});

function normalizeMemberCoupons(data: any) {
  return Array.isArray(data)
    ? data.map((item: any) => ({
      ...item,
      thresholdAmount: Number(item.thresholdAmount ?? 0),
      discountAmount: Number(item.discountAmount ?? 0)
    }))
    : [];
}

async function loadCouponTemplates() {
  loadingCoupons.value = true;
  try {
    const data = await fetchCouponTemplates();
    couponTemplates.value = data.map((item: any) => ({
      ...item,
      thresholdAmount: Number(item.thresholdAmount ?? 0),
      discountAmount: Number(item.discountAmount ?? 0),
      totalCount: Number(item.totalCount ?? 0),
      issuedCount: Number(item.issuedCount ?? 0)
    }));
  } catch {
    ElMessage.error("优惠券模板加载失败，请确认后端服务可用。");
  } finally {
    loadingCoupons.value = false;
  }
}

async function loadPromotions() {
  loadingPromotions.value = true;
  try {
    const data = await fetchPromotions();
    promotions.value = data.map((item: any) => ({
      ...item,
      discountValue: Number(item.discountValue ?? 0),
      memberOnly: Number(item.memberOnly ?? 0)
    }));
  } catch {
    ElMessage.error("促销活动加载失败，请确认后端服务可用。");
  } finally {
    loadingPromotions.value = false;
  }
}

async function loadMembers() {
  try {
    const data = await fetchMembers({ status: 1 });
    members.value = data.map((item: any) => ({
      ...item,
      balance: Number(item.balance ?? 0),
      points: Number(item.points ?? 0)
    }));
  } catch {
    ElMessage.error("会员列表加载失败，营销中心无法执行发券。");
  }
}

async function loadAnalysis() {
  try {
    const [overviewData, memberData] = await Promise.all([
      fetchMerchantOverview(),
      fetchMerchantMemberAnalysis()
    ]);
    overview.value = {
      orderCount: Number(overviewData.orderCount ?? 0),
      salesAmount: Number(overviewData.salesAmount ?? 0),
      discountAmount: Number(overviewData.discountAmount ?? 0),
      averageOrderAmount: Number(overviewData.averageOrderAmount ?? 0)
    };
    memberAnalysis.value = {
      memberCount: Number(memberData.memberCount ?? 0),
      activeMemberCount: Number(memberData.activeMemberCount ?? 0),
      totalBalance: Number(memberData.totalBalance ?? 0),
      averagePoints: Number(memberData.averagePoints ?? 0)
    };
  } catch {
    ElMessage.warning("营销效果分析数据加载失败，列表功能仍可继续使用。");
  }
}

function openCouponDialog(item?: CouponTemplateItem) {
  editingCouponId.value = item?.id ?? null;
  couponForm.value = item
    ? {
        templateName: item.templateName,
        couponType: item.couponType,
        thresholdAmount: Number(item.thresholdAmount ?? 0),
        discountAmount: Number(item.discountAmount ?? 0),
        totalCount: Number(item.totalCount ?? 0),
        status: item.status,
        expireTime: item.expireTime ?? defaultDateTime(7)
      }
    : createCouponFormState();
  couponDialogVisible.value = true;
}

function openPromotionDialog(item?: PromotionItem) {
  editingPromotionId.value = item?.id ?? null;
  promotionForm.value = item
    ? {
        promotionName: item.promotionName,
        promotionType: item.promotionType,
        discountValue: Number(item.discountValue ?? 0),
        startTime: item.startTime ?? defaultDateTime(0),
        endTime: item.endTime ?? defaultDateTime(3),
        status: item.status,
        memberOnly: item.memberOnly ?? 0
      }
    : createPromotionFormState();
  promotionDialogVisible.value = true;
}

function duplicateCouponTemplate(item: CouponTemplateItem) {
  editingCouponId.value = null;
  couponForm.value = {
    templateName: `${item.templateName}-副本`,
    couponType: item.couponType,
    thresholdAmount: Number(item.thresholdAmount ?? 0),
    discountAmount: Number(item.discountAmount ?? 0),
    totalCount: Number(item.totalCount ?? 0),
    status: item.status,
    expireTime: item.expireTime ?? defaultDateTime(7)
  };
  couponDialogVisible.value = true;
}

function duplicatePromotion(item: PromotionItem) {
  editingPromotionId.value = null;
  promotionForm.value = {
    promotionName: `${item.promotionName}-副本`,
    promotionType: item.promotionType,
    discountValue: Number(item.discountValue ?? 0),
    startTime: defaultDateTime(0),
    endTime: defaultDateTime(3),
    status: item.status,
    memberOnly: item.memberOnly ?? 0
  };
  promotionDialogVisible.value = true;
}

async function submitCouponTemplate() {
  const form = couponFormRef.value;
  if (!form) {
    return;
  }
  const valid = await form.validate().catch(() => false);
  if (!valid) {
    return;
  }
  if (couponForm.value.discountAmount > couponForm.value.thresholdAmount && couponForm.value.couponType === 1) {
    ElMessage.warning("满减券的优惠金额不应大于门槛金额。");
    return;
  }

  savingCoupon.value = true;
  try {
    if (editingCouponId.value) {
      await updateCouponTemplate(editingCouponId.value, { ...couponForm.value });
      ElMessage.success("券模板已更新。");
    } else {
      await createCouponTemplate({ ...couponForm.value });
      ElMessage.success("券模板已创建。");
    }
    couponDialogVisible.value = false;
    editingCouponId.value = null;
    await loadCouponTemplates();
  } catch {
    ElMessage.error("券模板保存失败，请检查权限或后端参数校验。");
  } finally {
    savingCoupon.value = false;
  }
}

async function submitPromotion() {
  const form = promotionFormRef.value;
  if (!form) {
    return;
  }
  const valid = await form.validate().catch(() => false);
  if (!valid) {
    return;
  }
  if (promotionForm.value.startTime >= promotionForm.value.endTime) {
    ElMessage.warning("活动结束时间需要晚于开始时间。");
    return;
  }
  if (promotionForm.value.promotionType === 1 && promotionForm.value.discountValue >= 1) {
    ElMessage.warning("折扣活动请输入 1 以内的小数，例如 0.85。");
    return;
  }

  savingPromotion.value = true;
  try {
    if (editingPromotionId.value) {
      await updatePromotion(editingPromotionId.value, { ...promotionForm.value });
      ElMessage.success("促销活动已更新。");
    } else {
      await createPromotion({ ...promotionForm.value });
      ElMessage.success("促销活动已创建。");
    }
    promotionDialogVisible.value = false;
    editingPromotionId.value = null;
    await loadPromotions();
  } catch {
    ElMessage.error("促销活动保存失败，请检查权限或后端参数校验。");
  } finally {
    savingPromotion.value = false;
  }
}

async function toggleCouponStatus(item: CouponTemplateItem) {
  try {
    await updateCouponTemplate(item.id, {
      templateName: item.templateName,
      couponType: item.couponType,
      thresholdAmount: Number(item.thresholdAmount ?? 0),
      discountAmount: Number(item.discountAmount ?? 0),
      totalCount: Number(item.totalCount ?? 0),
      status: item.status === 1 ? 0 : 1,
      expireTime: item.expireTime ?? defaultDateTime(7)
    });
    ElMessage.success(item.status === 1 ? "券模板已停用。" : "券模板已启用。");
    await loadCouponTemplates();
  } catch {
    ElMessage.error("券模板状态更新失败。");
  }
}

async function togglePromotionStatus(item: PromotionItem) {
  try {
    await updatePromotion(item.id, {
      promotionName: item.promotionName,
      promotionType: item.promotionType,
      discountValue: Number(item.discountValue ?? 0),
      startTime: item.startTime ?? defaultDateTime(0),
      endTime: item.endTime ?? defaultDateTime(3),
      status: item.status === 1 ? 0 : 1,
      memberOnly: item.memberOnly ?? 0
    });
    ElMessage.success(item.status === 1 ? "促销活动已停用。" : "促销活动已启用。");
    await loadPromotions();
  } catch {
    ElMessage.error("促销活动状态更新失败。");
  }
}

async function handleIssueCoupon(templateId: number) {
  if (!selectedMemberId.value) {
    ElMessage.warning("请先选择要发券的会员。");
    return;
  }
  issuingTemplateId.value = templateId;
  try {
    await issueCoupon(templateId, selectedMemberId.value);
    ElMessage.success("发券成功。");
    await Promise.all([loadCouponTemplates(), loadMemberCouponsIfNeeded()]);
  } catch {
    ElMessage.error("发券失败，请检查模板状态、库存和会员信息。");
  } finally {
    issuingTemplateId.value = null;
  }
}

async function handleBatchIssueCoupon() {
  if (!batchTemplateId.value) {
    ElMessage.warning("请先选择要批量发放的券模板。");
    return;
  }
  if (batchMemberIds.value.length === 0) {
    ElMessage.warning("请至少选择一位会员。");
    return;
  }

  batchIssuing.value = true;
  let successCount = 0;
  for (const memberId of batchMemberIds.value) {
    try {
      await issueCoupon(batchTemplateId.value, memberId);
      successCount += 1;
    } catch {
      // Continue issuing to the remaining members.
    }
  }
  batchIssuing.value = false;

  if (successCount === batchMemberIds.value.length) {
    ElMessage.success(`批量发券完成，共成功 ${successCount} 张。`);
  } else {
    ElMessage.warning(`批量发券结束，成功 ${successCount} / ${batchMemberIds.value.length}。`);
  }

  batchMemberIds.value = [];
  batchGroup.value = "custom";
  await loadCouponTemplates();
  await loadMemberCouponsIfNeeded();
}

function applyBatchGroup(group: string) {
  batchGroup.value = group;
  if (group === "all") {
    batchMemberIds.value = members.value.map((item) => item.id);
    return;
  }
  if (group === "high-points") {
    batchMemberIds.value = members.value.filter((item) => item.points >= 500).map((item) => item.id);
    return;
  }
  if (group === "has-balance") {
    batchMemberIds.value = members.value.filter((item) => item.balance > 0).map((item) => item.id);
    return;
  }
  if (group === "new-member") {
    batchMemberIds.value = members.value.filter((item) => item.points === 0 && item.balance === 0).map((item) => item.id);
    return;
  }
  if (group === "high-balance") {
    batchMemberIds.value = members.value.filter((item) => item.balance >= 100).map((item) => item.id);
    return;
  }
  batchMemberIds.value = [];
}

async function loadMemberCouponsIfNeeded() {
  if (!selectedMemberId.value) {
    return;
  }
  loadingMemberCoupons.value = true;
  try {
    const data = await fetchMemberCoupons(selectedMemberId.value);
    memberCoupons.value = normalizeMemberCoupons(data);
  } catch {
    memberCoupons.value = [];
  } finally {
    loadingMemberCoupons.value = false;
  }
}

function createCouponFormState() {
  return {
    templateName: "",
    couponType: 1,
    thresholdAmount: 100,
    discountAmount: 20,
    totalCount: 100,
    status: 1,
    expireTime: defaultDateTime(7)
  };
}

function createPromotionFormState() {
  return {
    promotionName: "",
    promotionType: 1,
    discountValue: 0.9,
    startTime: defaultDateTime(0),
    endTime: defaultDateTime(3),
    status: 1,
    memberOnly: 0
  };
}

function defaultDateTime(daysToAdd: number) {
  const date = new Date();
  date.setDate(date.getDate() + daysToAdd);
  date.setSeconds(0, 0);
  return formatDateToInput(date);
}

function formatDateToInput(date: Date) {
  const year = date.getFullYear();
  const month = `${date.getMonth() + 1}`.padStart(2, "0");
  const day = `${date.getDate()}`.padStart(2, "0");
  const hours = `${date.getHours()}`.padStart(2, "0");
  const minutes = `${date.getMinutes()}`.padStart(2, "0");
  const seconds = `${date.getSeconds()}`.padStart(2, "0");
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
}

function couponTypeText(type?: number) {
  if (type === 1) {
    return "满减券";
  }
  if (type === 2) {
    return "立减券";
  }
  return "通用券";
}

function couponStatusText(status?: number) {
  if (status === 1) {
    return "未使用";
  }
  if (status === 2) {
    return "已使用";
  }
  return "未知";
}

function promotionTypeText(type?: number) {
  if (type === 1) {
    return "折扣";
  }
  if (type === 2) {
    return "立减";
  }
  return "活动";
}

function promotionValueText(type?: number, value?: number) {
  if (type === 1) {
    return `${((value ?? 0) * 10).toFixed(1)} 折`;
  }
  return `¥ ${Number(value ?? 0).toFixed(2)}`;
}

function promotionAudienceText(memberOnly?: number) {
  return memberOnly === 1 ? "仅会员" : "全部顾客";
}

function promotionStatusText(item: PromotionItem) {
  if (item.status !== 1) {
    return "停用";
  }
  const now = Date.now();
  const start = item.startTime ? new Date(item.startTime).getTime() : 0;
  const end = item.endTime ? new Date(item.endTime).getTime() : 0;
  if (start && now < start) {
    return "未开始";
  }
  if (end && now > end) {
    return "已结束";
  }
  return "进行中";
}

function promotionTagType(item: PromotionItem) {
  const status = promotionStatusText(item);
  if (status === "进行中") {
    return "success";
  }
  if (status === "未开始") {
    return "warning";
  }
  return "info";
}

function formatDateTime(value?: string | null) {
  if (!value) {
    return "-";
  }
  return value.replace("T", " ");
}

function formatRange(start?: string | null, end?: string | null) {
  return `${formatDateTime(start)} 至 ${formatDateTime(end)}`;
}

function remainingDays(value: string) {
  const diff = new Date(value).getTime() - Date.now();
  return Math.ceil(diff / (24 * 60 * 60 * 1000));
}
</script>

<style scoped>
.marketing-layout {
  display: grid;
  gap: 18px;
}

.marketing-hero,
.marketing-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.marketing-hero {
  display: grid;
  gap: 20px;
}

.hero-copy {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.marketing-hero h3,
.marketing-panel h4 {
  margin: 0;
}

.marketing-hero p,
.marketing-panel p,
.form-tip {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.hero-stats,
.analysis-cards,
.alert-strip {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.hero-card,
.analysis-card,
.alert-card {
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(13, 111, 97, 0.08);
}

.hero-card span,
.analysis-card span,
.hero-card small,
.analysis-card small {
  display: block;
}

.hero-card strong,
.analysis-card strong {
  display: block;
  margin: 8px 0;
  font-size: 28px;
  color: var(--brand-deep);
}

.hero-card small,
.analysis-card small {
  color: var(--ink-soft);
}

.alert-card {
  background: rgba(197, 127, 44, 0.1);
  border-color: rgba(197, 127, 44, 0.22);
}

.alert-card span,
.alert-card strong,
.alert-card small {
  display: block;
}

.alert-card strong {
  margin: 8px 0;
  font-size: 24px;
  color: #9c5e12;
}

.alert-card small {
  color: var(--ink-soft);
  line-height: 1.6;
}

.marketing-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.marketing-grid--summary {
  grid-template-columns: 1.1fr 0.9fr;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 18px;
}

.panel-head__actions {
  min-width: 260px;
}

.panel-head__actions--compact {
  min-width: 0;
}

.panel-head__actions--wide {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  min-width: 360px;
}

.member-banner {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.empty-box {
  padding: 18px;
  border-radius: 18px;
  text-align: center;
  color: var(--ink-soft);
  background: rgba(255, 255, 255, 0.72);
}

.timeline-list {
  display: grid;
  gap: 12px;
}

.timeline-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.88);
}

.timeline-item strong,
.timeline-item span {
  display: block;
}

.timeline-item span {
  margin-top: 6px;
  color: var(--ink-soft);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.batch-shortcuts {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.shortcut-tag {
  cursor: pointer;
}

.batch-grid {
  display: grid;
  grid-template-columns: 1fr 1.4fr auto;
  gap: 14px;
  align-items: center;
}

.batch-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 14px;
  color: var(--ink-soft);
}

@media (max-width: 1100px) {
  .marketing-grid,
  .marketing-grid--summary,
  .form-grid,
  .batch-grid {
    grid-template-columns: 1fr;
  }

  .panel-head,
  .hero-copy {
    flex-direction: column;
  }

  .panel-head__actions,
  .panel-head__actions--wide {
    width: 100%;
    min-width: 0;
  }
}
</style>
