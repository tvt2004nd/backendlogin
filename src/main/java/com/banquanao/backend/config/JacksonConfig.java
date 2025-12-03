package com.banquanao.backend.config;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

import org.springframework.context.annotation.Bean; // Mặc dù bạn không dùng LocalDate, vẫn nên có để tương lai
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary // Đảm bảo ObjectMapper này được sử dụng làm primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Tắt việc ghi Date dưới dạng timestamp (số mili giây từ epoch)
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Đặt định dạng ngày tháng cụ thể và múi giờ cho việc tuần tự hóa/giải tuần tự hóa
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        // ĐÂY LÀ PHẦN QUAN TRỌNG: Đặt múi giờ của SimpleDateFormat thành UTC
        // Điều này khiến Jackson coi các đối tượng Date là ngày theo UTC khi chuyển đổi thành chuỗi.
        // Khi bạn muốn ngày 20/01 xuất hiện, nó sẽ lấy 00:00:00 UTC của ngày 20/01.
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC")); 
        
        objectMapper.setDateFormat(dateFormat);

        // Đăng ký JavaTimeModule để hỗ trợ các đối tượng java.time (LocalDate, LocalDateTime)
        // nếu bạn có ý định sử dụng chúng trong tương lai.
        objectMapper.registerModule(new JavaTimeModule());

        return objectMapper;
    }
}
