# 数据模型（Room 实体 / JSON 映射对象）保留字段与类名，避免反射访问被裁剪
-keep class com.chjzh.quiz.data.** { *; }
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
