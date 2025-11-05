package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.service.WebSocketService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 订单服务实现类
 * 提供订单相关的业务逻辑处理，包括下单、支付、查询、取消、接单、拒单、派送、完成、催单等功能
 * 支持用户端和管理端的不同业务场景
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private WebSocketService webSocketService;

    /**
     * 用户下单
     * 创建订单记录，包括订单基本信息和订单明细
     * 需要校验购物车和地址信息，下单成功后清空购物车
     *
     * @param ordersSubmitDTO 订单提交信息，包含地址ID、支付方式、备注等
     * @return OrderSubmitVO 订单提交结果，包含订单号、订单金额、下单时间
     * @throws AddressBookBusinessException 地址为空，不能下单
     * @throws ShoppingCartBusinessException 购物车为空，不能下单
     */
    @Transactional
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        log.info("用户下单开始，addressBookId={}", ordersSubmitDTO.getAddressBookId());
        
        //异常情况的处理（收货地址为空、购物车为空）
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if (addressBook == null) {
            log.error("地址簿为空，addressBookId={}", ordersSubmitDTO.getAddressBookId());
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        //查询当前用户的购物车数据
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);

        if (shoppingCartList == null || shoppingCartList.size() == 0) {
            log.error("购物车为空，userId={}", userId);
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        //计算订单总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ShoppingCart cart : shoppingCartList) {
            BigDecimal itemAmount = cart.getAmount().multiply(new BigDecimal(cart.getNumber()));
            totalAmount = totalAmount.add(itemAmount);
        }
        log.info("订单总金额：{}", totalAmount);

        //构造订单数据
        Orders order = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, order);
        String orderNumber = String.valueOf(System.currentTimeMillis());
        order.setNumber(orderNumber);  // 数据库使用的是number字段
        order.setOrderNumber(orderNumber);  // 同时设置orderNumber以保持兼容性
        order.setOrderTime(LocalDateTime.now());
        order.setPayStatus(Orders.UN_PAID);
        order.setStatus(Orders.PENDING_PAYMENT);
        order.setPhone(addressBook.getPhone());
        order.setConsignee(addressBook.getConsignee());
        order.setAddress(addressBook.getProvinceName() + addressBook.getCityName() + 
                        addressBook.getDistrictName() + addressBook.getDetail());
        order.setUserId(userId);
        order.setAmount(totalAmount);

        //向订单表插入1条数据
        orderMapper.insert(order);
        log.info("订单创建成功，orderId={}, orderNumber={}", order.getId(), order.getNumber());

        //订单明细数据
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(order.getId());
            orderDetailList.add(orderDetail);
        }

        //向明细表插入n条数据
        orderDetailMapper.insertBatch(orderDetailList);
        log.info("订单明细创建成功，明细数量={}", orderDetailList.size());

        //清理购物车中的数据
        shoppingCartMapper.deleteByUserId(userId);
        log.info("购物车清空成功，userId={}", userId);

        //封装返回结果
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .orderNumber(order.getNumber())  // 使用number字段
                .orderAmount(totalAmount)
                .orderTime(order.getOrderTime())
                .build();

        log.info("用户下单完成，orderNumber={}, amount={}", order.getNumber(), totalAmount);
        return orderSubmitVO;
    }

    /**
     * 订单支付
     * 模拟订单支付，更新订单状态为待接单
     * 实际应用中需要调用微信支付API生成预支付交易单
     *
     * @param ordersPaymentDTO 支付请求参数，包含订单号
     * @return OrderPaymentVO 支付结果，包含支付参数（测试模式返回模拟数据）
     * @throws OrderBusinessException 订单不存在或订单状态错误
     * @throws Exception 支付失败
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("订单支付开始，orderNumber={}", ordersPaymentDTO.getOrderNumber());
        
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getById(userId);
        
        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumberAndUserId(ordersPaymentDTO.getOrderNumber(), userId);
        if (ordersDB == null) {
            log.error("订单不存在，orderNumber={}", ordersPaymentDTO.getOrderNumber());
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        
        // 验证订单是否已支付（如果已支付，直接返回支付信息，不报错）
        if (ordersDB.getPayStatus().equals(Orders.PAID)) {
            log.warn("【测试模式】订单已支付，返回模拟支付结果，orderNumber={}", ordersPaymentDTO.getOrderNumber());
            // 直接返回模拟支付结果，不再重复更新状态
            OrderPaymentVO vo = new OrderPaymentVO();
            vo.setNonceStr("mock_nonce_" + System.currentTimeMillis());
            vo.setPaySign("mock_sign");
            vo.setTimeStamp(String.valueOf(System.currentTimeMillis()));
            vo.setSignType("RSA");
            vo.setPackageStr("prepay_id=mock_prepay_id");
            return vo;
        }
        
        log.info("订单验证通过，准备调用微信支付，orderNumber={}, amount={}", 
            ordersPaymentDTO.getOrderNumber(), ordersDB.getAmount());

        // 模拟支付成功（跳过实际微信支付调用）
        log.warn("【测试模式】跳过实际微信支付，直接模拟支付成功");
        
        // 直接更新订单状态为已支付
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)  // 待接单
                .payStatus(Orders.PAID)          // 已支付
                .checkoutTime(LocalDateTime.now())
                .build();
        orderMapper.update(orders);
        
        log.info("【测试模式】订单状态已更新为已支付，orderNumber={}", ordersPaymentDTO.getOrderNumber());
        
        // 返回模拟的支付结果
        OrderPaymentVO vo = new OrderPaymentVO();
        vo.setNonceStr("mock_nonce_" + System.currentTimeMillis());
        vo.setPaySign("mock_sign");
        vo.setTimeStamp(String.valueOf(System.currentTimeMillis()));
        vo.setSignType("RSA");
        vo.setPackageStr("prepay_id=mock_prepay_id");
        
        log.info("【测试模式】模拟支付成功，orderNumber={}", ordersPaymentDTO.getOrderNumber());

        return vo;
    }

    /**
     * 查询订单详情
     * 查询指定订单的详细信息，包括订单基本信息和订单明细列表
     *
     * @param id 订单ID
     * @return OrderVO 订单详细信息，包含订单和订单明细列表
     */
    public OrderVO orderDetail(Long id) {
        // 根据id查询订单
        Orders orders = orderMapper.getById(id);

        // 查询该订单对应的菜品/套餐明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(orders.getId());

        // 将该订单及其详情封装到OrderVO并返回
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);

        return orderVO;
    }

    /**
     * 用户取消订单
     * 用户取消订单，将订单状态改为已取消，并退款
     * 只有待付款或待接单状态的订单可以取消
     *
     * @param id 订单ID
     * @throws OrderBusinessException 订单不存在或订单状态不允许取消
     * @throws Exception 退款失败
     */
    public void userCancelById(Long id) throws Exception {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(id);

        // 校验订单是否存在
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消
        if (ordersDB.getStatus() > 2) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());

        // 订单处于待接单状态下取消，需要进行退款
        if (ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            //调用微信支付退款接口
            weChatPayUtil.refund(
                    ordersDB.getOrderNumber(), //商户订单号
                    ordersDB.getOrderNumber(), //商户退款单号
                    new BigDecimal(0.01), //退款金额，单位 元
                    new BigDecimal(0.01)); //原订单金额

            //支付状态修改为 退款
            orders.setPayStatus(Orders.REFUND);
        }

        // 更新订单状态、取消原因、取消时间
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason("用户主动取消");
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    /**
     * 再来一单
     * 根据历史订单重新创建订单，将订单中的商品重新加入购物车
     *
     * @param id 历史订单ID
     */
    public void repetition(Long id) {
        // 查询原订单的购物车信息
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);
        
        // 将原订单的购物车信息添加到当前用户的购物车中
        Long userId = BaseContext.getCurrentId();
        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart shoppingCart = new ShoppingCart();
            shoppingCart.setUserId(userId);
            shoppingCart.setDishId(orderDetail.getDishId());
            shoppingCart.setSetmealId(orderDetail.getSetmealId());
            shoppingCart.setDishFlavor(orderDetail.getDishFlavor());
            shoppingCart.setNumber(orderDetail.getNumber());
            shoppingCart.setAmount(orderDetail.getAmount());
            shoppingCart.setImage(orderDetail.getImage());
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartList.add(shoppingCart);
        }
        
        // 批量插入购物车数据
        for (ShoppingCart shoppingCart : shoppingCartList) {
            shoppingCartMapper.insert(shoppingCart);
        }
    }

    /**
     * 历史订单查询（用户端）
     * 分页查询当前用户的历史订单，支持按订单状态筛选
     *
     * @param page 页码
     * @param pageSize 每页记录数
     * @param status 订单状态（可选，1-待付款 2-待接单 3-已接单 4-派送中 5-已完成 6-已取消）
     * @return PageResult 分页结果，包含总记录数和订单列表（包含订单明细）
     */
    public PageResult pageQuery4User(int page, int pageSize, Integer status) {
        // 设置分页参数
        PageHelper.startPage(page, pageSize);
        
        // 构造查询条件
        OrdersPageQueryDTO ordersPageQueryDTO = new OrdersPageQueryDTO();
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        ordersPageQueryDTO.setStatus(status);
        
        // 执行分页查询
        Page<Orders> pageResult = orderMapper.pageQuery(ordersPageQueryDTO);
        
        // 转换为OrderVO列表
        List<OrderVO> orderVOList = new ArrayList<>();
        if (pageResult != null && pageResult.getTotal() > 0) {
            pageResult.forEach(orders -> {
                Long ordersId = orders.getId();
                // 查询订单明细
                List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(ordersId);
                
                OrderVO orderVO = new OrderVO();
                BeanUtils.copyProperties(orders, orderVO);
                orderVO.setOrderDetailList(orderDetailList);
                orderVOList.add(orderVO);
            });
        }
        
        return new PageResult(pageResult.getTotal(), orderVOList);
    }

    /**
     * 微信支付
     * 调用微信支付接口生成预支付交易单
     * 实际应用中需要配置微信支付参数
     *
     * @param orderNumber 订单号
     * @throws OrderBusinessException 订单不存在、订单状态错误或用户未绑定微信
     * @throws Exception 支付失败
     */
    public void pay(String orderNumber) throws Exception {
        log.info("发起微信支付，orderNumber={}", orderNumber);
        
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        
        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumberAndUserId(orderNumber, userId);
        if (ordersDB == null) {
            log.error("订单不存在，orderNumber={}", orderNumber);
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        
        // 验证订单状态
        if (!ordersDB.getStatus().equals(Orders.PENDING_PAYMENT)) {
            log.error("订单状态不正确，orderNumber={}, status={}", orderNumber, ordersDB.getStatus());
            throw new OrderBusinessException("订单状态错误，无法支付");
        }
        
        // 验证是否已支付
        if (ordersDB.getPayStatus().equals(Orders.PAID)) {
            log.error("订单已支付，orderNumber={}", orderNumber);
            throw new OrderBusinessException("该订单已支付");
        }
        
        // 根据用户id查询用户信息获取openid
        User user = userMapper.getById(ordersDB.getUserId());
        if (user == null || user.getOpenid() == null) {
            log.error("用户openid不存在，userId={}", ordersDB.getUserId());
            throw new OrderBusinessException("用户未绑定微信，无法支付");
        }
        
        log.info("调用微信支付接口，orderNumber={}, amount={}, openid={}", 
            orderNumber, ordersDB.getAmount(), user.getOpenid());
        
        // 调用微信支付接口
        JSONObject jsonObject = weChatPayUtil.pay(
                ordersDB.getOrderNumber(), // 商户订单号
                ordersDB.getAmount(), // 支付金额
                "苍穹外卖订单", // 商品描述
                user.getOpenid() // 微信用户的openid
        );
        
        // 如果支付失败，抛出异常
        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            log.error("订单已支付，orderNumber={}", orderNumber);
            throw new OrderBusinessException("该订单已支付");
        }
        
        log.info("微信支付调用成功，orderNumber={}", orderNumber);
    }

    /**
     * 支付成功回调
     * 微信支付平台回调接口，用于接收支付结果通知
     * 更新订单状态并发送来单提醒给商家
     *
     * @param map 支付回调参数，包含订单号、交易流水号、支付状态等信息
     * @throws OrderBusinessException 订单不存在或支付回调数据异常
     * @throws Exception 处理失败
     */
    @Transactional
    public void payNotify(Map<String, String> map) throws Exception {
        // 微信支付回调处理
        log.info("收到支付成功回调：{}", map);

        // 从回调中获取订单号
        String orderNumber = map.get("out_trade_no");
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            log.error("支付回调缺少订单号");
            throw new OrderBusinessException("支付回调数据异常");
        }
        
        log.info("处理支付回调，orderNumber={}", orderNumber);
        
        // 支付回调无法获取userId，需要添加不带userId的查询方法
        // 暂时使用userId=null绕过，实际应添加 getByNumber(String orderNumber) 方法
        // TODO: 添加OrderMapper.getByNumber方法
        Orders ordersDB = orderMapper.getByNumberAndUserId(orderNumber, null);
        if (ordersDB == null) {
            log.error("订单不存在，orderNumber={}", orderNumber);
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        
        // 验证订单是否已支付（防止重复回调）
        if (ordersDB.getPayStatus().equals(Orders.PAID)) {
            log.warn("订单已支付，忽略重复回调，orderNumber={}", orderNumber);
            return;
        }
        
        // 获取交易流水号
        String transactionId = map.get("transaction_id");
        log.info("支付成功，orderNumber={}, transactionId={}, amount={}", 
            orderNumber, transactionId, ordersDB.getAmount());

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);
        
        log.info("订单支付状态更新成功，orderId={}, orderNumber={}", ordersDB.getId(), orderNumber);
        
        // 发送来单提醒
        webSocketService.sendOrderNotice(ordersDB.getId());
        
        log.info("来单提醒发送成功，orderId={}", ordersDB.getId());
    }

    /**
     * 订单搜索（管理端）
     * 支持多条件组合查询订单，包括订单号、手机号、状态、时间范围等
     *
     * @param page 页码
     * @param pageSize 每页记录数
     * @param number 订单号（可选，模糊查询）
     * @param phone 手机号（可选，模糊查询）
     * @param status 订单状态（可选，1-待付款 2-待接单 3-已接单 4-派送中 5-已完成 6-已取消）
     * @param beginTime 开始时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime 结束时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     * @return PageResult 分页结果，包含总记录数和订单列表（包含订单明细）
     */
    public PageResult pageQuery(int page, int pageSize, String number, String phone, Integer status, String beginTime, String endTime) {
        // 设置分页参数
        PageHelper.startPage(page, pageSize);
        
        // 构造查询条件
        OrdersPageQueryDTO ordersPageQueryDTO = new OrdersPageQueryDTO();
        ordersPageQueryDTO.setPage(page);
        ordersPageQueryDTO.setPageSize(pageSize);
        ordersPageQueryDTO.setNumber(number);
        ordersPageQueryDTO.setPhone(phone);
        ordersPageQueryDTO.setStatus(status);
        if (beginTime != null && !beginTime.isEmpty()) {
            ordersPageQueryDTO.setBeginTimeLDT(LocalDateTime.parse(beginTime));
        }
        if (endTime != null && !endTime.isEmpty()) {
            ordersPageQueryDTO.setEndTimeLDT(LocalDateTime.parse(endTime));
        }
        
        // 执行分页查询
        Page<Orders> pageResult = orderMapper.pageQuery(ordersPageQueryDTO);
        
        // 转换为OrderVO列表
        List<OrderVO> orderVOList = new ArrayList<>();
        if (pageResult != null && pageResult.getTotal() > 0) {
            pageResult.forEach(orders -> {
                Long ordersId = orders.getId();
                // 查询订单明细
                List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(ordersId);
                
                OrderVO orderVO = new OrderVO();
                BeanUtils.copyProperties(orders, orderVO);
                orderVO.setOrderDetailList(orderDetailList);
                orderVOList.add(orderVO);
            });
        }
        
        return new PageResult(pageResult.getTotal(), orderVOList);
    }

    /**
     * 各个状态的订单数量统计
     * 统计各个订单状态的数量，用于数据展示
     *
     * @return OrderStatisticsVO 订单统计信息，包含待接单、待派送、派送中的订单数量
     */
    public OrderStatisticsVO statistics() {
        // 查询待接单数量
        Integer toBeConfirmed = orderMapper.countStatus(Orders.TO_BE_CONFIRMED);

        // 查询待派送数量
        Integer confirmed = orderMapper.countStatus(Orders.CONFIRMED);

        // 查询派送中数量
        Integer deliveryInProgress = orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS);

        // 封装结果
        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();
        orderStatisticsVO.setToBeConfirmed(toBeConfirmed);
        orderStatisticsVO.setConfirmed(confirmed);
        orderStatisticsVO.setDeliveryInProgress(deliveryInProgress);
        return orderStatisticsVO;
    }

    /**
     * 接单
     * 商家接单，将订单状态从待接单改为已接单
     * 发送来单提醒给商家
     *
     * @param ordersConfirmDTO 接单请求参数，包含订单ID
     */
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        Orders orders = Orders.builder()
                .id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED)
                .build();

        orderMapper.update(orders);
        
        // 发送来单提醒
        webSocketService.sendOrderNotice(ordersConfirmDTO.getId());
    }

    /**
     * 拒单
     * 商家拒单，将订单状态改为已取消，并退款给用户
     * 只有待接单状态的订单可以拒单
     *
     * @param ordersRejectionDTO 拒单请求参数，包含订单ID和拒单原因
     * @throws Exception 退款失败
     */
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) throws Exception {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(ordersRejectionDTO.getId());

        // 订单状态为待接单才能拒单
        if (ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            // 如果是微信支付，需要退款
            if (ordersDB.getPayStatus().equals(Orders.PAID)) {
                // 【测试模式】模拟退款成功（跳过实际微信退款调用）
                log.warn("【测试模式】跳过实际微信退款，模拟退款成功，orderNumber={}, amount={}", 
                    ordersDB.getNumber(), ordersDB.getAmount());
            }

            // 更新订单状态、拒单原因、取消时间
            Orders orders = new Orders();
            orders.setId(ordersDB.getId());
            orders.setStatus(Orders.CANCELLED);
            orders.setRejectionReason(ordersRejectionDTO.getRejectionReason());
            orders.setCancelTime(LocalDateTime.now());

            orderMapper.update(orders);
            
            log.info("拒单成功，orderId={}, reason={}", ordersDB.getId(), ordersRejectionDTO.getRejectionReason());
        }
    }

    /**
     * 管理端取消订单
     * 商家取消订单，将订单状态改为已取消，并退款给用户
     *
     * @param ordersCancelDTO 取消订单请求参数，包含订单ID和取消原因
     * @throws Exception 退款失败
     */
    public void adminCancel(OrdersCancelDTO ordersCancelDTO) throws Exception {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(ordersCancelDTO.getId());

        // 如果是微信支付，需要退款
        if (ordersDB.getPayStatus().equals(Orders.PAID)) {
            // 【测试模式】模拟退款成功（跳过实际微信退款调用）
            log.warn("【测试模式】跳过实际微信退款，模拟退款成功，orderNumber={}, amount={}", 
                ordersDB.getNumber(), ordersDB.getAmount());
        }

        // 更新订单状态、取消原因、取消时间
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(ordersCancelDTO.getCancelReason());
        orders.setCancelTime(LocalDateTime.now());

        orderMapper.update(orders);
        
        log.info("管理端取消订单成功，orderId={}, reason={}", ordersDB.getId(), ordersCancelDTO.getCancelReason());
    }

    /**
     * 派送订单
     * 商家派送订单，将订单状态从已接单改为派送中
     * 发送来单提醒给商家
     *
     * @param id 订单ID
     */
    public void delivery(Long id) {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(id);

        // 更新订单状态为派送中
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);

        orderMapper.update(orders);
        
        // 发送来单提醒
        webSocketService.sendOrderNotice(id);
    }

    /**
     * 完成订单
     * 商家完成订单，将订单状态从派送中改为已完成
     * 记录配送时间，发送来单提醒给商家
     *
     * @param id 订单ID
     */
    public void complete(Long id) {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(id);

        // 更新订单状态为已完成
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.COMPLETED);
        orders.setDeliveryTime(LocalDateTime.now());

        orderMapper.update(orders);
        
        // 发送来单提醒
        webSocketService.sendOrderNotice(id);
    }

    /**
     * 用户催单
     * 用户催单，发送催单消息给商家
     * 只有待接单、已接单状态的订单可以催单
     *
     * @param id 订单ID
     */
    public void reminder(Long id) {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(id);
        
        // 检查订单是否存在
        if (ordersDB == null) {
            log.info("催单失败，订单不存在，订单号: {}", id);
            return;
        }

        // 检查订单状态是否为待接单或待派送状态（即商家还未处理的订单）
        if (ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED) || ordersDB.getStatus().equals(Orders.CONFIRMED)) {
            // 发送催单提醒给管理端
            webSocketService.sendReminderNotice(id);
        } else {
            // 订单状态不支持催单
            log.info("订单状态不支持催单，订单号: {}, 状态: {}", id, ordersDB.getStatus());
        }
    }
    
}