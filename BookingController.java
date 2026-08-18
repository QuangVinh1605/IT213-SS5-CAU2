package com.example.ss05.controller;

import com.example.ss05.service.BookingService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/booking")
public class BookingController {
    private final ChatClient chatClient;
    public BookingController(ChatClient.Builder builder, BookingService bookingService){
        this.chatClient=builder
                .defaultTools(bookingService)
                .build();
    }
    @GetMapping("/check")
    public String checkRoom(@RequestParam String message){
        java.time.LocalDate ToDay = java.time.LocalDate.now();

        String HuongDanHeThong="Ban la tro ly dat phong khach san."+
                "ngay hom nay la: "+ ToDay.toString() +
                "neu khach hang nhan cac tu nhu  'ngay mai','tuan sau' thi lay moc  thoi gian lal ngay hom nay de cong them"+
                "bay buoc chuyen doi ngay thang sang chuan yyyy-MM-dd truoc khi goi ham tra cuu"+
                "tuyet doi khong truyen chu(string tuong doi)0 vao bien ngya thang.";
        return this.chatClient.prompt()
                .system(HuongDanHeThong)
                .user(message)
                .call()
                .content();
    }
}
