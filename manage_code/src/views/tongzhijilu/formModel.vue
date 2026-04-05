<template>
	<el-dialog
		:title="formModelTitle"
		:visible.sync="dialogFormVisible"
		width="700px"
		:before-close="dialogClose"
		:close-on-click-modal="false"
		:close-on-press-escape="false"
		append-to-body>
		<el-form ref="form" :model="form" :rules="rules" label-width="120px" class="form" >
			<el-form-item label="通知编号" prop="tongzhibianhao">
				<el-input v-model="form.tongzhibianhao" placeholder="通知编号" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="账号" prop="zhanghao">
				<el-input v-model="form.zhanghao" placeholder="账号" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="手机" prop="shouji">
				<el-input v-model="form.shouji" placeholder="手机" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="通知内容" prop="tongzhineirong">
				<el-input type="textarea" v-model="form.tongzhineirong" placeholder="通知内容" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="发送状态" prop="songzhuangtai">
				<el-tag v-if="form.songzhuangtai=='发送成功'" type="success">发送成功</el-tag>
				<el-tag v-else-if="form.songzhuangtai=='发送失败'" type="danger">发送失败</el-tag>
				<el-tag v-else type="warning">发送中</el-tag>
			</el-form-item>
			<el-form-item label="重试次数" prop="chongshicishu">
				<el-input-number v-model="form.chongshicishu" :min="0" :disabled="true"></el-input-number>
			</el-form-item>
			<el-form-item label="创建时间" prop="addtime">
				<el-input v-model="form.addtime" placeholder="创建时间" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="最近重试时间" prop="zuijinchongshishijian">
				<el-input v-model="form.zuijinchongshishijian" placeholder="最近重试时间" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="错误信息" prop="cuowuxinxi">
				<el-input type="textarea" v-model="form.cuowuxinxi" placeholder="错误信息" :disabled="true"></el-input>
			</el-form-item>
		</el-form>
		<div slot="footer" class="dialog-footer">
			<el-button @click="dialogClose">取 消</el-button>
		</div>
	</el-dialog>
</template>
<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance,
		watch,
		nextTick
	} from 'vue'
	import {
		ElMessage,
		ElMessageBox
	} from 'element-plus'
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const emit = defineEmits(['formModelChange'])

	const dialogFormVisible = ref(false)
	const formRef = ref(null)
	const formModelType = ref('')
	const formModelTitle = ref('')

	const form = ref({})
	const rules = ref({})

	const dialogClose = () => {
		dialogFormVisible.value = false
		formRef.value?.resetFields()
		form.value = {}
	}

	const init = (id = null, type = 'add', crossName = null, crossRow = null, crossTable = null,statusColumnName=null,tips=null,statusColumnValue=null) => {
		formModelType.value = type
		if (type == 'add') {
			formModelTitle.value = '新增'
		} else if (type == 'edit') {
			formModelTitle.value = '修改'
		} else if (type == 'info') {
			formModelTitle.value = '详情'
		} else if (type == 'cross') {
			formModelTitle.value = crossName
		}

		dialogFormVisible.value = true

		nextTick(() => {
			if (id) {
				context.$http({
					url: `tongzhijilu/info/${id}`,
					method: 'get'
				}).then(res => {
					form.value = res.data.data
				})
			} else {
				form.value = {}
			}
		})
	}

	defineExpose({
		init
	})
</script>
<style lang="scss" scoped>
	.form {
		margin-top: 20px;
		:deep(.el-form-item__label) {
			font-weight: bold;
		}
	}
</style>
