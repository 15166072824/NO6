<template>
	<div class="addEdit-block">
		<el-dialog
			title=""
			:visible.sync="dialogVisible"
			:before-close="handleClose">
			<div slot="title" class="dialog-title">{{title}}</div>
			<el-form
				class="add-update-preview"
				ref="ruleForm"
				:model="ruleForm"
				:rules="rules"
				label-width="180px"
			>
				<el-form-item class="input" label="通知编号" prop="tongzhibianhao" v-if="type!='cross'">
					<el-input v-model="ruleForm.tongzhibianhao" placeholder="通知编号" readonly></el-input>
				</el-form-item>
				<el-form-item class="input" label="预约编号" prop="yuyuebianhao">
					<el-input v-model="ruleForm.yuyuebianhao" placeholder="预约编号" readonly></el-input>
				</el-form-item>
				<el-form-item class="input" label="医生账号" prop="yishengzhanghao">
					<el-input v-model="ruleForm.yishengzhanghao" placeholder="医生账号" readonly></el-input>
				</el-form-item>
				<el-form-item class="input" label="用户账号" prop="zhanghao">
					<el-input v-model="ruleForm.zhanghao" placeholder="用户账号" readonly></el-input>
				</el-form-item>
				<el-form-item class="select" label="通知类型" prop="tongzhileixing">
					<el-select v-model="ruleForm.tongzhileixing" placeholder="请选择通知类型">
						<el-option label="预约成功通知" :value="1"></el-option>
						<el-option label="就诊前24小时提醒" :value="2"></el-option>
						<el-option label="就诊前1小时提醒" :value="3"></el-option>
						<el-option label="就诊当天提醒" :value="4"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item class="textarea" label="通知内容" prop="tongzhineirong">
					<el-input type="textarea" :rows="3" v-model="ruleForm.tongzhineirong" placeholder="通知内容"></el-input>
				</el-form-item>
				<el-form-item class="select" label="发送状态" prop="fasongzhuangtai">
					<el-select v-model="ruleForm.fasongzhuangtai" placeholder="请选择发送状态">
						<el-option label="待发送" :value="0"></el-option>
						<el-option label="发送成功" :value="1"></el-option>
						<el-option label="发送失败" :value="2"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item class="select" label="接收状态" prop="jieshouzhuangtai">
					<el-select v-model="ruleForm.jieshouzhuangtai" placeholder="请选择接收状态">
						<el-option label="未接收" :value="0"></el-option>
						<el-option label="已接收" :value="1"></el-option>
						<el-option label="已读" :value="2"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item class="date" label="计划发送时间" prop="jihuafasongshijian">
					<el-date-picker
						v-model="ruleForm.jihuafasongshijian"
						type="datetime"
						placeholder="选择计划发送时间">
					</el-date-picker>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogVisible = false">取 消</el-button>
				<el-button type="primary" @click="onSubmit" :disabled="isSubmitting">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>
<script>
export default {
	data() {
		return {
			type: '',
			title: '',
			dialogVisible: false,
			isSubmitting: false,
			ruleForm: {
				tongzhibianhao: '',
				yuyuebianhao: '',
				yishengzhanghao: '',
				zhanghao: '',
				tongzhileixing: 1,
				tongzhineirong: '',
				fasongzhuangtai: 0,
				jieshouzhuangtai: 0,
				jihuafasongshijian: '',
			},
			rules: {
				tongzhileixing: [{ required: true, message: '通知类型不能为空', trigger: 'change' }],
				tongzhineirong: [{ required: true, message: '通知内容不能为空', trigger: 'blur' }],
			},
		}
	},
	methods: {
		// 初始化
		init(id, type, crossRow) {
			this.type = type
			if(type=='add'){
				this.title = '新增通知记录'
				this.ruleForm.tongzhibianhao = String(new Date().getTime())
			}else if(type=='edit'){
				this.title = '修改通知记录'
				this.getInfo(id)
			}else if(type=='cross'){
				this.title = crossRow.title || '添加通知记录'
				// 跨表数据填充
				for(let x in crossRow){
					if(x=='yuyuebianhao'){
						this.ruleForm.yuyuebianhao = crossRow[x]
					}
					if(x=='yishengzhanghao'){
						this.ruleForm.yishengzhanghao = crossRow[x]
					}
					if(x=='zhanghao'){
						this.ruleForm.zhanghao = crossRow[x]
					}
				}
				this.ruleForm.tongzhibianhao = String(new Date().getTime())
			}
			this.dialogVisible = true
		},
		getInfo(id) {
			this.$http({
				url: `tongzhijilu/info/${id}`,
				method: "get"
			}).then(({ data }) => {
				if (data && data.code === 0) {
					this.ruleForm = data.data
				}
			});
		},
		onSubmit() {
			this.$refs["ruleForm"].validate(valid => {
				if (valid) {
					this.isSubmitting = true
					let url = this.type=='add' || this.type=='cross' ? 'tongzhijilu/add' : 'tongzhijilu/update'
					this.$http({
						url: url,
						method: "post",
						data: this.ruleForm
					}).then(({ data }) => {
						if (data && data.code === 0) {
							this.$message({
								message: "操作成功",
								type: "success",
								duration: 1500,
								onClose: () => {
									this.dialogVisible = false
									this.isSubmitting = false
									this.$parent.getList()
								}
							});
						} else {
							this.$message.error(data.msg);
							this.isSubmitting = false
						}
					});
				}
			});
		},
		handleClose() {
			this.dialogVisible = false
			this.$refs.ruleForm.resetFields()
		},
	}
}
</script>
<style lang="scss" scoped>
.addEdit-block {
	padding: 20px;
}
.dialog-title {
	font-size: 18px;
	font-weight: bold;
}
</style>
