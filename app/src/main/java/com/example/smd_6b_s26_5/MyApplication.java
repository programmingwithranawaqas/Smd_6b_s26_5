package com.example.smd_6b_s26_5;

import android.app.Application;

import java.util.ArrayList;

public class MyApplication extends Application {
    public static ArrayList<Person> persons;

    @Override
    public void onCreate() {
        super.onCreate();
        persons = new ArrayList<>();
        persons.add(new Person("Ali", "123456", null));
        persons.add(new Person("Khan", "123321", null));
        
    }
}
