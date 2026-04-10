import pandas as pd
# 读取文件
df = pd.read_excel("E:\学习\SLS产品销售统计表.xls")
# （1）计算各年度各产品的销售金额，并作为新列添加到数据表
df['销售金额'] = df['单价'] * df['数量']
# （2）汇总各产品5年的销售总额
total_sales = df.groupby('产品')['销售金额'].sum().reset_index(name='销售总额')
# （3）对各产品销售总额降序排序
total_sales = total_sales.sort_values(by='销售总额', ascending=False)
# （4）保存分析结果到新文件，将文件后缀改为 .xlsx
with pd.ExcelWriter('SLS产品销售数据表_分析结果.xlsx') as writer:
    df.to_excel(writer, sheet_name='销售明细', index=False)
    total_sales.to_excel(writer, sheet_name='产品销售总额', index=False)