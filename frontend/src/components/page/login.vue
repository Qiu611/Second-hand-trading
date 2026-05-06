<template>
  <div class="login-container">
    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- 左侧欢迎区域 -->
      <div class="welcome-section">
        <div class="welcome-content">
          <div class="logo">
            <i class="el-icon-s-shop"></i>
          </div>
          <h1 class="welcome-title">校园二手交易</h1>
          <p class="welcome-subtitle">让闲置物品找到新主人</p>
          <div class="feature-list">
            <div class="feature-item">
              <i class="el-icon-check"></i>
              <span>安全可靠的交易环境</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-check"></i>
              <span>便捷的校园交易体验</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-check"></i>
              <span>丰富的商品种类</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="form-section">
        <div class="form-content">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-subtitle">请登录您的账户</p>

          <el-form ref="form" :model="userForm" class="login-form">
            <div class="input-group">
              <div class="input-icon">
                <i class="el-icon-user"></i>
              </div>
              <el-input
                  placeholder="请输入手机号"
                  v-model="userForm.accountNumber"
                  class="login-input"
                  size="large">
              </el-input>
            </div>

            <div class="input-group">
              <div class="input-icon">
                <i class="el-icon-lock"></i>
              </div>
              <el-input
                  placeholder="请输入密码"
                  v-model="userForm.userPassword"
                  class="login-input"
                  @keyup.enter.native="login"
                  show-password
                  size="large">
              </el-input>
            </div>

            <el-button
                type="primary"
                class="login-btn"
                @click="login"
                :loading="loading">
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form>

          <div class="form-footer">
            <div class="footer-links">
              <router-link to="/sign-in" class="link-item">
                <i class="el-icon-user"></i>
                <span>注册新账户</span>
              </router-link>
              <router-link to="/login-admin" class="link-item">
                <i class="el-icon-s-custom"></i>
                <span>管理员登录</span>
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "login",
  data() {
    return {
      userForm: {
        accountNumber: '',
        userPassword: ''
      },
      loading: false
    };
  },

  methods: {
    login() {
      if (!this.userForm.accountNumber || !this.userForm.userPassword) {
        this.$message.warning('请输入手机号和密码');
        return;
      }

      this.loading = true;
      this.$api.userLogin({
        accountNumber: this.userForm.accountNumber,
        userPassword: this.userForm.userPassword
      }).then(res => {
        console.log(res);
        if (res.status_code === 1) {
          res.data.signInTime = res.data.signInTime.substring(0,10);
          this.$globalData.userInfo = res.data;
          this.$message.success('登录成功！');
          this.$router.replace({path: '/index'});
        } else {
          this.$message.error(res.msg);
        }
      }).catch(error => {
        this.$message.error('登录失败，请稍后重试');
        console.error(error);
      }).finally(() => {
        this.loading = false;
      });
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url("../../img/bg.png");
  padding: 20px;
  position: relative;
}

.login-card {
  width: 900px;
  height: 550px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  overflow: hidden;
  position: relative;
}

/* 左侧欢迎区域 */
.welcome-section {
  flex: 1;
  background: #b5bfec;
  color: white;
  padding: 50px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.welcome-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, transparent 100%);
}

.welcome-content {
  text-align: center;
  position: relative;
  z-index: 1;
}

.logo {
  width: 70px;
  height: 70px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 30px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.logo i {
  font-size: 32px;
  color: white;
}

.welcome-title {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 12px;
  color: white;
}

.welcome-subtitle {
  font-size: 15px;
  opacity: 0.9;
  margin-bottom: 40px;
  color: rgba(255, 255, 255, 0.9);
}

.feature-list {
  text-align: left;
  max-width: 250px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
  padding: 8px 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.feature-item i {
  margin-right: 10px;
  color: white;
  font-size: 12px;
}

.feature-item span {
  color: white;
  font-weight: 500;
}

/* 右侧表单区域 */
.form-section {
  flex: 1;
  padding: 60px 50px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-content {
  width: 100%;
  max-width: 320px;
}

.form-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
  text-align: center;
}

.form-subtitle {
  color: #666;
  text-align: center;
  margin-bottom: 40px;
  font-size: 14px;
}

.login-form {
  width: 100%;
}

.input-group {
  position: relative;
  margin-bottom: 24px;
}

.input-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  color: #999;
  font-size: 16px;
}

.login-input >>> .el-input__inner {
  padding-left: 48px;
  height: 48px;
  border-radius: 12px;
  border: 1px solid #e8e8e8;
  background: #fafafa;
  font-size: 14px;
  transition: all 0.3s ease;
}

.login-input >>> .el-input__inner:focus {
  border-color: #1890ff;
  background: white;
  box-shadow: 0 0 0 3px rgba(24, 144, 255, 0.08);
}

.login-input >>> .el-input__inner:hover {
  border-color: #d9d9d9;
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  background: #010f21;
  border: none;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: #40a9ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.3);
}

.login-btn:active {
  transform: translateY(0);
}

.form-footer {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.footer-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.link-item {
  display: flex;
  align-items: center;
  color: #1890ff;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  padding: 8px 12px;
  border-radius: 8px;
  background: #f8f9fa;
}

.link-item:hover {
  color: #40a9ff;
  background: #e6f7ff;
  transform: translateY(-1px);
}

.link-item i {
  margin-right: 6px;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    height: auto;
    width: 100%;
    max-width: 400px;
  }

  .welcome-section {
    padding: 40px 30px;
  }

  .form-section {
    padding: 40px 30px;
  }

  .welcome-title {
    font-size: 22px;
  }

  .form-title {
    font-size: 22px;
  }

  .footer-links {
    flex-direction: column;
    gap: 12px;
  }

  .link-item {
    justify-content: center;
    width: 100%;
  }
}

@media (max-width: 480px) {
  .login-container {
    padding: 16px;
  }

  .welcome-section,
  .form-section {
    padding: 32px 24px;
  }

  .welcome-title {
    font-size: 20px;
  }

  .form-title {
    font-size: 20px;
  }

  .feature-list {
    max-width: 100%;
  }

  .feature-item {
    padding: 8px;
    font-size: 13px;
  }
}
</style>
