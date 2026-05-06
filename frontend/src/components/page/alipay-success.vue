<template>
  <div>
    <app-head></app-head>
    <app-body>
      <div class="payment-success-container">
        <div class="success-card">
          <div class="success-icon">
            <i class="el-icon-circle-check"></i>
          </div>
          <h1 class="success-title">支付成功</h1>
          <div class="order-info">
            <p class="order-number">订单号: {{ orderNo || '未知订单' }}</p>
            <p class="order-amount">支付金额: <span class="price">¥{{ price || '0.00' }}</span></p>
          </div>
          <div class="success-description">
            <p>您的订单已支付成功，感谢您的购买！</p>
            <p>卖家将尽快为您发货</p>
          </div>
          <div class="action-buttons">
            <el-button type="primary" round @click="goToOrder" icon="el-icon-document">查看订单</el-button>
            <el-button round @click="goToHome" icon="el-icon-s-home">返回首页</el-button>
          </div>
        </div>
      </div>
      <app-foot></app-foot>
    </app-body>
  </div>
</template>

<script>
import AppHead from '../common/AppHeader.vue';
import AppBody from '../common/AppPageBody.vue';
import AppFoot from '../common/AppFoot.vue';

export default {
  name: 'AlipaySuccess',
  components: {
    AppHead,
    AppBody,
    AppFoot
  },
  data() {
    return {
      orderNo: '', // 订单号（out_trade_no）
      price: '',   // 支付金额（total_amount）
      orderId: ''  // 订单ID（可选，后续查详情用）
    }
  },
  mounted() {
    // 页面加载后立即解析URL参数
    this.parseUrlParams();
  },
  methods: {
    // 核心修改：解析哈希路由后的参数，兼容?xx=xx&yy=yy格式
    parseUrlParams() {
      try {
        const fullUrl = window.location.href;
        console.log('支付成功页完整URL:', fullUrl);
        let params = {};

        // 处理Vue哈希路由：先分割#，再分割?获取参数部分
        const hashPart = fullUrl.split('#')[1] || '';
        const queryPart = hashPart.split('?')[1] || '';

        if (queryPart) {
          // 分割多个参数，循环解析
          queryPart.split('&').forEach(item => {
            const [key, value] = item.split('=');
            if (key && value) {
              // 解码URL特殊字符（如%20等）
              params[key] = decodeURIComponent(value);
            }
          });
        }

        console.log('解析后的URL参数:', params);

        // 赋值核心参数：使用支付宝官方参数名 out_trade_no / total_amount
        this.orderNo = params.out_trade_no || '';
        let amount = params.total_amount || '0';

        // 金额格式化：确保保留2位小数，非数字则置为0.00
        if (!isNaN(parseFloat(amount))) {
          this.price = parseFloat(amount).toFixed(2);
        } else {
          this.price = '0.00';
        }

        // 可选：如果后端传了orderId，直接赋值
        this.orderId = params.orderId || '';

        console.log('最终订单信息:', {
          orderNo: this.orderNo,
          price: this.price,
          orderId: this.orderId
        });

        // 无订单号时的友好提示
        if (!this.orderNo) {
          this.$message.warning('未获取到订单信息，若有问题请联系客服');
        }

      } catch (error) {
        console.error('解析订单参数失败:', error);
        this.$message.error('解析订单信息出错，若有问题请联系客服');
        this.price = '0.00';
      }
    },
    // 跳转到订单页（优先使用orderId，其次使用orderNo）
    goToOrder() {
      if (this.orderId) {
        // 优先使用数据库订单ID
        window.location.href = `${window.location.origin}/#/order?id=${this.orderId}`;
      } else if (this.orderNo) {
        // 没有订单ID时使用支付宝订单号
        window.location.href = `${window.location.origin}/#/order?orderNo=${this.orderNo}`;
      } else {
        this.$message.error('未获取到订单信息，无法查看订单');
      }
    },
    // 返回首页
    goToHome() {
      window.location.href = `${window.location.origin}/#/`;
    }
  }
}
</script>

<style scoped>
.payment-success-container {
  min-height: 85vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  padding: 20px;
}

.success-card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 40px;
  text-align: center;
  width: 100%;
  max-width: 500px;
}

.success-icon {
  font-size: 80px;
  color: #67c23a;
  margin-bottom: 20px;
}

.success-title {
  font-size: 28px;
  color: #303133;
  margin-bottom: 20px;
}

.order-info {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
  border-left: 4px solid #67c23a;
}

.order-number, .order-amount {
  margin: 10px 0;
  color: #606266;
  font-size: 16px;
}

.price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}

.success-description {
  color: #606266;
  margin-bottom: 30px;
  line-height: 1.6;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
}

@media (max-width: 768px) {
  .success-card {
    padding: 30px 20px;
  }

  .success-icon {
    font-size: 60px;
  }

  .success-title {
    font-size: 24px;
  }

  .action-buttons {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
