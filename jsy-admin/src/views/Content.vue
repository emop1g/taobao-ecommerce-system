<template>
  <div>
    <el-card>
      <template #header><div style="display:flex;justify-content:space-between"><span>文章管理</span><el-button type="primary" @click="openDialog()">新建文章</el-button></div></template>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="100" />
        <el-table-column prop="visit" label="访问量" width="80" />
        <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status==1?'success':'info'" size="small">{{ row.status==1?'已发布':'隐藏' }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="150">
          <template #default="{row}"><el-button size="small" @click="openDialog(row)">编辑</el-button><el-button size="small" type="danger" @click="del(row.id)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dVisible" :title="isEdit?'编辑文章':'新建文章'" width="860px" top="30px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="请输入文章标题" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="form.author" placeholder="请输入作者" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.synopsis" type="textarea" :rows="2" placeholder="请输入文章摘要" /></el-form-item>
        <el-form-item label="封面图片"><el-input v-model="form.coverImage" placeholder="请输入封面图片URL" /></el-form-item>
        <el-form-item label="正文">
          <div style="border:1px solid #dcdfe6;border-radius:4px">
            <Toolbar style="border-bottom:1px solid #dcdfe6" :editor="editorRef" :defaultConfig="toolbarConfig" mode="simple" />
            <Editor style="height:350px;overflow-y:hidden" :defaultConfig="editorConfig" mode="simple" v-model="form.content" @onCreated="onEditorCreated" />
          </div>
        </el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="隐藏" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, shallowRef, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import api from '../api'

const list=ref([]),loading=ref(false),dVisible=ref(false),isEdit=ref(false)
const form=reactive({id:null,title:'',author:'',synopsis:'',content:'',coverImage:'',status:1})
const editorRef = shallowRef()
const toolbarConfig = { excludeKeys: ['group-video'] }
const editorConfig = { placeholder: '请输入文章正文...' }

function onEditorCreated(editor) { editorRef.value = editor }

watch(dVisible, async v => {
  if (!v) return
  await nextTick()
  if (editorRef.value) editorRef.value.setHtml(form.content || '')
})

onMounted(load)
function load(){loading.value=true;api.get('/admin/content/list').then(r=>{if(r.code===200)list.value=r.data}).finally(()=>loading.value=false)}
function openDialog(row){isEdit.value=!!row;Object.assign(form,{id:null,title:'',author:'',synopsis:'',content:'',coverImage:'',status:1},row||{});dVisible.value=true}
async function save(){const method=isEdit.value?'put':'post';const url='/admin/content'+(isEdit.value?'':'?');const body={title:form.title,author:form.author||'',synopsis:form.synopsis||'',content:form.content||'',coverImage:form.coverImage||'',status:form.status};if(isEdit.value)body.id=form.id;const r=method==='put'?await api.put(url,body):await api.post(url,body);if(r.code===200){ElMessage.success(r.message);dVisible.value=false;load()}}
async function del(id){await ElMessageBox.confirm('确定删除？','提示',{type:'warning'});await api.delete('/admin/content/'+id);ElMessage.success('已删除');load()}
</script>
