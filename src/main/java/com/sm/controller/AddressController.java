package com.sm.controller;


import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sm.domain.dto.AddressDTO;
import com.sm.domain.po.Address;
import com.sm.service.IAddressService;
import com.sm.common.exception.BadRequestException;
import com.sm.common.utils.BeanUtils;
import com.sm.common.utils.CollUtils;
import com.sm.common.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;



import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 虎哥
 */
@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
@Tag(name = "收货地址管理接口")
public class AddressController {

    private final IAddressService addressService;

    @Operation(summary = "根据id查询地址")
    @GetMapping("{addressId}")
    @Parameter(name = "id",description = "地址id")
    public AddressDTO findAddressById(@PathVariable("addressId") Long id) {
        // 1.根据id查询
        Address address = addressService.getById(id);
        // 2.判断当前用户
        Long userId = UserContext.getUser();
        if(!address.getUserId().equals(userId)){
            throw new BadRequestException("地址不属于当前登录用户");
        }
        return BeanUtils.copyBean(address, AddressDTO.class);
    }
    @Operation(summary = "查询当前用户地址列表")
    @GetMapping
    public List<AddressDTO> findMyAddresses() {
        // 1.查询列表
        List<Address> list = addressService.query().eq("user_id", UserContext.getUser()).list();
        // 2.判空
        if (CollUtils.isEmpty(list)) {
            return CollUtils.emptyList();
        }
        // 3.转vo
        return BeanUtils.copyList(list, AddressDTO.class);
    }
    @PostMapping
    public boolean addAddress(@RequestBody AddressDTO addressDTO){
        Address address = BeanUtils.copyBean(addressDTO, Address.class);
        address.setUserId(UserContext.getUser());
        if (address.getIsDefault()==1){
            addressService.update(new UpdateWrapper<Address>().eq("is_default",1).set("is_default",0));
        }
        return addressService.save(address);
    }

    @PutMapping("/{id}")
    public boolean updateAddress(@PathVariable("id") Long id,@RequestBody AddressDTO addressDTO){
        Address address = BeanUtils.copyBean(addressDTO, Address.class);
        address.setId(id);
        if (address.getIsDefault()==1){
            addressService.update(new UpdateWrapper<Address>().eq("is_default",1).set("is_default",0));
        }
        return addressService.updateById(address);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public boolean deleteAddress(@PathVariable("id") Long id){
        Address byId = addressService.getById(id);
        if (byId.getIsDefault()==1) {
            List<Address> list = addressService.list();
            Address address = list.get(0);
            addressService.update(new UpdateWrapper<Address>().eq("id",address.getId()).set("is_default",1));
        }
        return addressService.removeById(id);
    }
}
