package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 条件查询
     *
     * @param addressBook
     * @return
     */
    public List<AddressBook> list(AddressBook addressBook) {
        return addressBookMapper.list(addressBook);
    }

    /**
     * 新增地址
     *
     * @param addressBook
     */
    public void save(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(StatusConstant.DISABLE);

        //如果只有一个地址则将这个地址设置为默认地址
        //查询有没有地址
        List<AddressBook> list = addressBookMapper.list(addressBook);

        //插入地址
        addressBookMapper.insert(addressBook);

        if (list.size() == 0) {
            addressBook.setIsDefault(StatusConstant.ENABLE);
            addressBookMapper.update(addressBook);
        }

    }

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    public AddressBook getById(Long id) {
        AddressBook addressBook = addressBookMapper.getById(id);
        return addressBook;
    }

    /**
     * 根据id修改地址
     *
     * @param addressBook
     */
    public void update(AddressBook addressBook) {
        addressBookMapper.update(addressBook);
    }

    /**
     * 设置默认地址
     *
     * @param addressBook
     */
    @Transactional
    public void setDefault(AddressBook addressBook) {
        //1、将当前用户的所有地址修改为非默认地址 update address_book set is_default = ? where user_id = ?
        addressBook.setIsDefault(0);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.updateIsDefaultByUserId(addressBook);

        //2、将当前地址改为默认地址 update address_book set is_default = ? where id = ?
        addressBook.setIsDefault(1);
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据id删除地址
     *
     * @param id
     */
    public void deleteById(Long id) {

        //若为默认地址，则设置新的默认地址
        AddressBook addressBook = addressBookMapper.getById(id);
        Long userId = BaseContext.getCurrentId();

        addressBookMapper.deleteById(id);

        //被删的是默认地址
        if (addressBook.getIsDefault() == 1) {
            //查询剩下地址
            List<AddressBook> list = addressBookMapper.list(addressBook);
            if (list != null && !list.isEmpty()) {
                //拿第一条设置为默认
                AddressBook newAddressBook = list.get(0);
                newAddressBook.setIsDefault(StatusConstant.ENABLE);
                addressBookMapper.update(newAddressBook);
            }
        }
    }

}
