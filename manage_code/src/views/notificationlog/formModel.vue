<template>
	<div class="formModel">
		<el-dialog v-model="formVisible" :title="formTitle" width="800px" :close-on-click-modal="false">
			<el-form ref="formRef" :model="form" label-width="120px">
				<el-row>
					<el-col :span="12">
						<el-form-item label="通知 ID">
							<el-input v-model="form.notificationId" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="通知类型">
							<el-input v-model="form.notificationType" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="接收者账号">
							<el-input v-model="form.recipientAccount" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="接收手机">
							<el-input v-model="form.recipientPhone" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="接收者姓名">
							<el-input v-model="form.recipientName" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="发送状态">
							<el-tag v-if="form.sendStatus==1" type="success">已发送</el-tag>
							<el-tag v-else-if="form.sendStatus==0" type="warning">待发送</el-tag>
							<el-tag v-else-if="form.sendStatus==-1" type="danger">失败</el-tag>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知内容">
							<el-input v-model="form.content" type="textarea" :rows="4" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="计划时间">
							<el-input v-model="form.scheduledTime" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="发送时间">
							<el-input v-model="form.sendTime" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="重试次数">
							<el-input v-model="form.retryCount" readonly></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24" v-if="form.failReason">
						<el-form-item label="失败原因">
							<el-input v-model="form.failReason" type="textarea" :rows="3" readonly></el-input>
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
		</el-dialog>
	</div>
</template>

<script setup>
import { ref, getCurrentInstance } from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties
const tableName = 'notificationlog'

const form = ref({})
const formVisible = ref(false)
const formTitle = ref('')
const formRef = ref(null)

const init = (id = null, type = 'info') => {
	form.value = {}
	if (type === 'add') {
		formTitle.value = '新增通知日志'
		formVisible.value = true
	} else if (type === 'info') {
		formTitle.value = '通知日志详情'
		context?.$http({
			url: `${tableName}/info/${id}`,
			method: 'get'
		}).then(res => {
			form.value = res.data.data
			formVisible.value = true
		})
	}
}

defineExpose({
	init
})
</script>

<style lang="scss" scoped>
.formModel {
	:deep(.el-dialog) {
		border-radius: 8px;
	}
}
</style>
