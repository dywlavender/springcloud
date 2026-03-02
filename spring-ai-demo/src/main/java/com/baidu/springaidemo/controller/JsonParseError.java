package com.baidu.springaidemo.controller;


//import com.alibaba.fastjson2.JSON;

import lombok.*;

import java.io.Serializable;

public class JsonParseError {

    public static void main(String[] args) {
//        Cat cat = new Cat("cat", 10);
//        Human human = new Human(cat, cat);
//        //fastjson 1.2.83 {"blackCat":{"age":10,"name":"cat"},"whiteCat":{"$ref":"$.blackCat"}}
//        //fastjson2 2.0.23  {"blackCat":{"age":10,"name":"cat"},"whiteCat":{"age":10,"name":"cat"}}
//
//        System.out.println(JSON.toJSONString(human));
//        //fastjson 1.2.83  Exception in thread "main" com.alibaba.fastjson.JSONException:
//        //fastjson 1.2.83 create instance error, null, public com.baidu.springaidemo.controller.Cat(java.lang.String,int)
//        //fastjson2 2.0.23 Human{BlackCat=Cat{name='cat', age=10}, WhiteCat=Cat{name='cat', age=10}}
//
//
//        Human human1 = JSON.parseObject(JSON.toJSONString(human), Human.class);
//        System.out.println(human1);
    }
}

@Data
@AllArgsConstructor
@NoArgsConstructor
class Cat{

    private String name;

    private Integer age;



    @Override
    public String toString() {
        return "Cat{" +
                "name='" + name + '\'' +
                ", age=" + age +
                '}';
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}


class Human {
    //    @NonNull
    private Cat BlackCat;
    //    @NonNull
    private Cat WhiteCat;

    public Human(Cat blackCat, Cat whiteCat) {
        BlackCat = blackCat;
        WhiteCat = whiteCat;
    }

    @Override
    public String toString() {
        return "Human{" +
                "BlackCat=" + BlackCat +
                ", WhiteCat=" + WhiteCat +
                '}';
    }
    public Human() {
    }

    public Cat getBlackCat() {
        return BlackCat;
    }

    public void setBlackCat(Cat blackCat) {
        BlackCat = blackCat;
    }

    public Cat getWhiteCat() {
        return WhiteCat;
    }

    public void setWhiteCat(Cat whiteCat) {
        WhiteCat = whiteCat;
    }
}


