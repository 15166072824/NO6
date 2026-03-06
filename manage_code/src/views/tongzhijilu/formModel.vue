<template>
	<el-dialog :title="formTitle" v-model="visible" width="700px">
		<el-form :model="form" label-width="120px">
			<el-form-item label="预约编号">
				<el-input v-model="form.yuyuebianhao" readonly></el-input>
			</el-form-item>
			<el-form-item label="通知类型">
				<el-tag v-if="form.tongzhileixing==1" type="success">预约成功通知</el-tag>
				<el-tag v-else-if="form.tongzhileixing==2" type="warning">就诊前一天提醒</el-tag>
				<el-tag v-else-if="form.tongzhileixing==3" type="danger">就诊前一小时提醒</el-tag>
				<span v-else>未知类型</span>
			</el-form-item>
			<el-form-item label="用户账号">
				<el-input v-model="form.zhanghao" readonly></el-input>
			</el-form-item>
			<el-form-item label="用户手机">
				<el-input v-model="form.shouji" readonly></el-input>
			</el-form-item>
			<el-form-item label="医生账号">
				<el-input v-model="form.yishengzhanghao" readonly></el-input>
			</el-form-item>
			<el-form-item label="就诊时间">
				<el-input v-model="form.jiuzhenshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="计划通知时间">
				<el-input v-model="form.jihuatongzhishijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="实际发送时间">
				<el-input v-model="form.shijifasongshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="发送状态">
				<el-tag v-if="form.fasongzhuangtai==0" type="info">待发送</el-tag>
				<el-tag v-else-if="form.fasongzhuangtai==1" type="success">发送成功</el-tag>
				<el-tag v-else-if="form.fasongzhuangtai==2" type="danger">发送失败</el-tag>
				<span v-else>未知</span>
			</el-form-item>
			<el-form-item label="接收状态">
				<el-tag v-if="form.jieshouzhuangtai==0" type="info">未确认</el-tag>
				<el-tag v-else-if="form.jieshouzhuangtai==1" type="success">已接收</el-tag>
				<el-tag v-else-if="form.jieshouzhuangtai==2" type="danger">接收失败</el-tag>
				<span v-else>未知</span>
			</el-form-item>
			<el-form-item label="重试次数">
				<el-input v-model="form.chongshicishu" readonly></el-input>
			</el-form-item>
			<el-form-item label="失败原因" v-if="form.shibaiyuanyin">
				<el-input type="textarea" v-model="form.shibaiyuanyin" rows="3" readonly></el-input>
			</el-form-item>
			<el-form-item label="通知内容">
				<el-input type="textarea" v-model="form.tongzhineirong" rows="4" readonly></el-input>
			</el-form-item>
			<el-form-item label="处理状态">
				<el-tag v-if="form.chulizhuangtai==0" type="info">未处理</el-tag>
				<el-tag v-else-if="form.chulizhuangtai==1" type="success">已处理</el-tag>
				<span v-else>未知</span>
			</el-form-item>
			<el-form-item label="处理备注" v-if="form.chulibeizhu">
				<el-input type="textarea" v-model="form.chulibeizhu" rows="3" readonly></el-input>
			</el-form-item>
			<el-form-item label="处理时间" v-if="form.chulishijian">
				<el-input v-model="form.chulishijian" readonly></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="dialog-footer">
				<el-button @click="visible = false">关闭</el-button>
				<el-button v-if="form.fasongzhuangtai==2" type="primary" @click="retryClick">重试发送</el-button>
				<el-button v-if="(form.fasongzhuangtai==2 || form.jieshouzhuangtai==2) && form.chulizhuangtai==0" type="warning" @click="handleClick">处理</el-button>
			</span>
		</template>
	</el-dialog>
	<!-- 处理弹窗 -->
	<el-dialog title="处理通知记录" v-model="handleVisible" width="500px" append-to-body>
		<el-form :model="handleForm" label-width="80px">
			<el-form-item label="处理备注">
				<el-input type="textarea" v-model="handleForm.beizhu" rows="4" placeholder="请输入处理备注"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="dialog-footer">
				<el-button @click="handleVisible = false">取消</el-button>
				<el-button type="primary" @click="handleSubmit">确定</el-button>
			</span>
		</template>
	</el-dialog>
</template>
<script setup>
import { ref, getCurrentInstance } from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties;
const tableName = 'tongzhijilu'

const visible = ref(false)
const formTitle = ref('通知详情')
const form = ref({})

const handleVisible = ref(false)
const handleForm = ref({
	id: null,
	beizhu: ''
})

const init = (id, type) => {
	if(type=='info'){
		formTitle.value = '通知详情'
	}
	getInfo(id)
	visible.value = true
}

const getInfo = (id) => {
	context.$http({
		url: `${tableName}/info/${id}`,
		method: 'get'
	}).then(res => {
		if(res.data.code==0){
			form.value = res.data.data
		}
	})
}

const retryClick = () => {
	context.$http({
		url: `${tableName}/retry/${form.value.id}`,
		method: 'post'
	}).then(res => {
		if(res.data.code==0){
			context?.$toolUtil.message(res.data.msg, 'success')
			getInfo(form.value.id)
			emit('formModelChange')
		}else{
			context?.$toolUtil.message(res.data.msg, 'error')
		}
	})
}

const handleClick = () => {
	handleForm.value.id = form.value.id
	handleForm.value.beizhu = ''
	handleVisible.value = true
}

const handleSubmit = () => {
	context.$http({
		url: `${tableName}/handle`,
		method: 'post',
		data: handleForm.value
	}).then(res => {
		if(res.data.code==0){
			context?.$toolUtil.message('处理成功', 'success')
			handleVisible.value = false
			getInfo(form.value.id)
			emit('formModelChange')
		}else{
			context?.$toolUtil.message(res.data.msg, 'error')
		}
	})
}

const emit = defineEmits(['formModelChange'])

defineExpose({
	init
})
</script>
<style lang="scss" scoped>
</style>
