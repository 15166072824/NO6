<template>
	<div class="formModel">
		<el-form ref="formRef" :model="form" label-width="120px">
			<el-form-item label="预约编号" prop="yuyuebianhao">
				<el-input v-model="form.yuyuebianhao" placeholder="预约编号" readonly></el-input>
			</el-form-item>
			<el-form-item label="医生账号" prop="yishengzhanghao">
				<el-input v-model="form.yishengzhanghao" placeholder="医生账号" readonly></el-input>
			</el-form-item>
			<el-form-item label="用户账号" prop="zhanghao">
				<el-input v-model="form.zhanghao" placeholder="用户账号" readonly></el-input>
			</el-form-item>
			<el-form-item label="通知类型" prop="tongzhileixing">
				<el-select v-model="form.tongzhileixing" placeholder="请选择通知类型" disabled>
					<el-option label="预约成功通知" :value="1"></el-option>
					<el-option label="24小时提醒" :value="2"></el-option>
					<el-option label="1小时提醒" :value="3"></el-option>
					<el-option label="15分钟提醒" :value="4"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="通知内容" prop="tongzhineirong">
				<el-input type="textarea" v-model="form.tongzhineirong" placeholder="通知内容" readonly></el-input>
			</el-form-item>
			<el-form-item label="发送状态" prop="fasongzhuangtai">
				<el-select v-model="form.fasongzhuangtai" placeholder="请选择发送状态" disabled>
					<el-option label="待发送" :value="0"></el-option>
					<el-option label="发送中" :value="1"></el-option>
					<el-option label="发送成功" :value="2"></el-option>
					<el-option label="发送失败" :value="3"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="发送时间" prop="fasongshijian">
				<el-input v-model="form.fasongshijian" placeholder="发送时间" readonly></el-input>
			</el-form-item>
			<el-form-item label="接收状态" prop="jieshouzhuangtai">
				<el-select v-model="form.jieshouzhuangtai" placeholder="请选择接收状态" disabled>
					<el-option label="未接收" :value="0"></el-option>
					<el-option label="已接收" :value="1"></el-option>
					<el-option label="已读" :value="2"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="接收时间" prop="jieshoushijian">
				<el-input v-model="form.jieshoushijian" placeholder="接收时间" readonly></el-input>
			</el-form-item>
			<el-form-item label="失败原因" prop="shibaiyuanyin">
				<el-input type="textarea" v-model="form.shibaiyuanyin" placeholder="失败原因" readonly></el-input>
			</el-form-item>
			<el-form-item label="重试次数" prop="chongshicishu">
				<el-input v-model="form.chongshicishu" placeholder="重试次数" readonly></el-input>
			</el-form-item>
			<el-form-item label="计划发送时间" prop="jihuafasongshijian">
				<el-input v-model="form.jihuafasongshijian" placeholder="计划发送时间" readonly></el-input>
			</el-form-item>
		</el-form>
		<div class="formModel_btn_box">
			<el-button class="formModel_cancel_btn" @click="closeDialog">关闭</el-button>
			<el-button class="formModel_confirm_btn" type="primary" @click="retryClick" v-if="form.fasongzhuangtai==3">重试发送</el-button>
		</div>
	</div>
</template>

<script>
	export default {
		props: {
			form: {
				type: Object,
				default: () => ({})
			}
		},
		methods: {
			closeDialog() {
				this.$emit('closeDialog')
			},
			retryClick() {
				this.$confirm('确认重试发送该通知？', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http.get('tongzhijilu/retry/' + this.form.id).then(res => {
						if (res.data.code == 0) {
							this.$message.success('重试发送成功')
							this.closeDialog()
						} else {
							this.$message.error(res.data.msg)
						}
					})
				})
			}
		}
	}
</script>

<style scoped>
	.formModel_btn_box {
		display: flex;
		justify-content: center;
		margin-top: 20px;
	}
</style>
