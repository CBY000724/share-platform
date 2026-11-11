package com.example.project.rental.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
        public static void main(String[] args) {

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            System.out.println("PW >> "+encoder.encode("1234"));
        }
}
