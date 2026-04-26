package com.re.bai4.controller;

import com.re.bai4.model.Food;
import com.re.bai4.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Controller
@RequestMapping("/food")
public class FoodController {
    private static final String UPLOAD_DIR = "/tmp/RikkeiFood_Temp/"; // do em dùng Macbook không có ổ C nên em thay C:/ thành tmp/

    private final FoodService foodService;

    @Autowired
    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping("/add")
    public String showAddFoodForm(Model model) {
        model.addAttribute("food", new Food());
        return "add-food";
    }

    @PostMapping("/add")
    public String addFood(@ModelAttribute("food") Food food,
                          @RequestParam("image") MultipartFile file,
                          Model model,
                          RedirectAttributes redirectAttributes) throws IOException {

        if (file == null || file.isEmpty()) {
            model.addAttribute("error", "Vui lòng đính kèm hình ảnh đại diện cho món ăn!");
            return "add-food";
        }

        String fileContentType = file.getContentType();
        if (fileContentType == null || !fileContentType.startsWith("image/")) {
            model.addAttribute("error", "Chỉ chấp nhận file định dạng hình ảnh (jpg, png, v.v...)!");
            return "add-food";
        }

        if (food.getPrice() == null || food.getPrice() < 0) {
            model.addAttribute("error", "Giá tiền không hợp lệ (Bắt buộc phải lớn hơn hoặc bằng 0)!");
            return "add-food";
        }

        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String originalFileName = file.getOriginalFilename();

        // lấy đuôi file ( như là .png, .jpg )
        int dotIndex = originalFileName.lastIndexOf(".");

        // phải kiểm tra dotIndex > 0 để tránh trường hợp người dùng đưa file không có . ở cuối -> dẫn đến bị -1 last idex crash chương trình
        String fileExtension = (dotIndex > 0) ? originalFileName.substring(dotIndex) : "";

        String uniqueFileName = UUID.randomUUID() + fileExtension;

        File dest = new File(UPLOAD_DIR + uniqueFileName);
        file.transferTo(dest);

        food.setImageUrl(UPLOAD_DIR + uniqueFileName);
        foodService.addFood(food);

        System.out.println("Đã thêm món mới: " + food.getName());
        System.out.println("Tổng số món trong danh sách: " + foodService.getAllFoods().size());

        redirectAttributes.addFlashAttribute("success", "Thêm món ăn thành công");
        model.addAttribute("food", new Food());

        return "redirect:/food/detail/" + food.getId();
    }

    @GetMapping("/detail/{id}")
    public String showFoodDetail(@PathVariable("id") int id, Model model) {
        Food food = foodService.getFoodById(id);

        if (food == null) {
            return "redirect:/food/add";
        }

        model.addAttribute("food", food);
        return "food-detail";
    }
}
