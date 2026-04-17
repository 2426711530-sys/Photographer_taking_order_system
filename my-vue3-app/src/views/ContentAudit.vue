<el-form-item label="审核规则" prop="auditRule">
  <el-select v-model="auditForm.auditRule" placeholder="请选择审核规则" style="width: 100%">
    <el-option label="图片涉黄" value="图片涉黄" />
    <el-option label="文案敏感词" value="文案敏感词" />
    <el-option label="违规内容" value="违规内容" />
    <el-option label="其他" value="其他" />
    <el-option label="通过" value="通过" />
  </el-select>
</el-form-item>