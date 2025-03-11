// package com.application.stringapp.config;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.context.event.ApplicationReadyEvent;
// import org.springframework.context.event.EventListener;
// import org.springframework.stereotype.Component;

// import com.application.stringapp.entity.Role;
// import com.application.stringapp.entity.UserEntity;
// import com.application.stringapp.repository.UserRepository;

// @Component
// public class DataInitializer {

//     @Autowired
//     private UserRepository userRepository;

//     @EventListener(ApplicationReadyEvent.class)
//     public void initData() {
//         if (userRepository.count() == 0) {  
//             UserEntity user = new UserEntity("lude", "lude@example.com", "lude", "lude",Role.USER);
//             userRepository.save(user);
//             System.out.println(" User added to MongoDB!");
//         } else {
//             System.out.println(" Users already exist in MongoDB.");
//         }
//     }
// }
