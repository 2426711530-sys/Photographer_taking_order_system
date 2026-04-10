package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.utils.RsaUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

// ... existing code ...
@RestController
@RequestMapping("/api/public")
@Tag(name = "公共接口", description = "无需认证的公共接口")
public class PublicController {

    /**
     * 获取RSA公钥
     * @return 公钥信息
     */
    @GetMapping("/getPublicKey")
    @Operation(summary = "获取RSA公钥", description = "获取用于加密的RSA公钥")
    public Result getPublicKey() {
        Map<String, String> result = new HashMap<>();
        String publicKey = RsaUtils.getPublicKey();
        // 将公钥包装成PEM格式
        String pemPublicKey = publicKey;
        result.put("publicKey", pemPublicKey);
        return Result.success(result);
    }
}
