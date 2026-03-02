from PIL import Image
import pytesseract
import pandas as pd

# 读取图片
image = Image.open('/Users/dongyangwei/Documents/image/WechatIMG129.jpg')

# 使用Tesseract进行OCR
text = pytesseract.image_to_string(image)

# 假设表格数据以制表符分隔
rows = text.split('\n')
data = [row.split('\t') for row in rows]

# 创建DataFrame
df = pd.DataFrame(data)

# 保存为Excel文件
df.to_excel('/Users/dongyangwei/Documents/image/output.xlsx', index=False)