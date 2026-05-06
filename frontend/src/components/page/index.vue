<template>
  <div>
    <app-head></app-head>
    <app-body>
      <div style="min-height: 85vh;">
        <!-- 页面标题和介绍 -->
        <div class="page-header">
          <div class="header-content">
            <h1 class="page-title">校园二手闲置交易平台</h1>
            <p class="page-description">让闲置物品找到新主人，创造绿色校园生活</p>
          </div>
        </div>

        <!-- 轮播图 -->
        <div class="carousel-section">
          <el-carousel :interval="4000" type="card" height="400px" arrow="always">
            <el-carousel-item v-for="(item, index) in carouselImages" :key="index">
              <el-image
                :src="item.url"
                fit="cover"
                style="width: 100%; height: 100%;">
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="carousel-caption">
                <h3>{{ item.title }}</h3>
                <p>{{ item.description }}</p>
              </div>
            </el-carousel-item>
          </el-carousel>
        </div>

        <!-- 分类标签 -->
        <div class="category-section">
          <div class="category-tabs">
            <div
                v-for="tab in tabs"
                :key="tab.name"
                :class="['tab-item', { active: labelName === tab.name }]"
                @click="switchTab(tab.name)"
            >
              <i :class="tab.icon"></i>
              <span>{{ tab.label }}</span>
            </div>
          </div>
        </div>

        <!-- 商品卡片列表 -->
        <div class="items-container">
          <div class="items-grid">
            <div
                class="item-card"
                v-for="(idle, index) in idleList"
                :key="index"
                @click="toDetails(idle)"
            >
              <div class="item-image-container">
                <el-image
                    class="item-image"
                    :src="idle.imgUrl"
                    fit="cover">
                  <div slot="error" class="image-slot">
                    <i class="el-icon-picture-outline"></i>
                    <span>暂无图片</span>
                  </div>
                </el-image>
                <div class="item-tag" v-if="getItemCategory(idle.idleLabel)">
                  {{ getItemCategory(idle.idleLabel) }}
                </div>
                <div class="item-price-tag" v-show="idle.idlePrice !== 0">
                  ¥{{ idle.idlePrice }}
                </div>
              </div>

              <div class="item-content">
                <h3 class="item-title">{{ idle.idleName }}</h3>
                <div class="item-info">
                  <div class="item-location">
                    <i class="el-icon-location"></i>
                    <span>{{ idle.idlePlace }}</span>
                  </div>
                  <div class="item-time">
                    <i class="el-icon-time"></i>
                    <span>{{ idle.timeStr }}</span>
                  </div>
                </div>

                <div class="user-section">
                  <el-avatar :size="28" :src="idle.user.avatar" class="user-avatar"></el-avatar>
                  <div class="user-details">
                    <div class="user-nickname">{{ idle.user.nickname }}</div>
                    <div class="user-status">在线</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="idleList.length === 0" class="empty-state">
            <div class="empty-icon-wrapper">
              <i class="el-icon-shopping-bag-1"></i>
            </div>
            <p class="empty-text">暂无商品信息</p>
            <p class="empty-desc">成为第一个发布闲置物品的人吧</p>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-container" v-if="idleList.length > 0">
          <el-pagination
              @current-change="handleCurrentChange"
              :current-page.sync="currentPage"
              :page-size="9"
              layout="prev, pager, next"
              :total="totalItem">
          </el-pagination>
        </div>

        <!-- 猜你喜欢 -->
        <div class="recommendation-section" v-if="recommendedItems.length > 0">
          <div class="section-header">
            <h2 class="section-title">
              <i class="el-icon-star-on"></i>
              猜你喜欢
            </h2>
            <p class="section-desc">根据你的浏览历史推荐</p>
          </div>
          <div class="recommendation-grid">
            <div
                class="item-card"
                v-for="(item, index) in recommendedItems"
                :key="index"
                @click="toDetails(item)"
            >
              <div class="item-image-container">
                <el-image
                    class="item-image"
                    :src="item.imgUrl"
                    fit="cover">
                  <div slot="error" class="image-slot">
                    <i class="el-icon-picture-outline"></i>
                    <span>暂无图片</span>
                  </div>
                </el-image>
                <div class="item-tag" v-if="getItemCategory(item.idleLabel)">
                  {{ getItemCategory(item.idleLabel) }}
                </div>
                <div class="item-price-tag" v-show="item.idlePrice !== 0">
                  ¥{{ item.idlePrice }}
                </div>
              </div>

              <div class="item-content">
                <h3 class="item-title">{{ item.idleName }}</h3>
                <div class="item-info">
                  <div class="item-location">
                    <i class="el-icon-location"></i>
                    <span>{{ item.idlePlace }}</span>
                  </div>
                  <div class="item-time">
                    <i class="el-icon-time"></i>
                    <span>{{ item.timeStr }}</span>
                  </div>
                </div>

                <div class="user-section">
                  <el-avatar :size="28" :src="item.user.avatar" class="user-avatar"></el-avatar>
                  <div class="user-details">
                    <div class="user-nickname">{{ item.user.nickname }}</div>
                    <div class="user-status">在线</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <app-foot></app-foot>
    </app-body>
  </div>
</template>

<script>
import AppHead from '../common/AppHeader.vue';
import AppBody from '../common/AppPageBody.vue'
import AppFoot from '../common/AppFoot.vue'

export default {
  name: "index",
  components: {
    AppHead,
    AppBody,
    AppFoot
  },
  data() {
    return {
      labelName: '0',
      idleList: [],
      recommendedItems: [],
      currentPage: 1,
      totalItem: 1,
      carouselImages: [
        {
          url: 'http://localhost:8080/image?imageName=file16524434384781012132.jpg',
          title: '热门推荐',
          description: '精选优质闲置商品，品质保证'
        },
        {
          url: 'http://localhost:8080/image?imageName=file16518892482061016image.jpg',
          title: '数码科技',
          description: '最新数码产品，科技改变生活'
        },
        {
          url: 'http://localhost:8080/image?imageName=file165244302831110091.jpg',
          title: '生活用品',
          description: '实用生活好物，提升生活品质'
        },
        {
          url: 'http://localhost:8080/image?imageName=file16518885783071010书234asdf.jfif',
          title: '图书笔记',
          description: '知识分享，学习进步'
        },
        {
          url: 'http://localhost:8080/image?imageName=file16468963766011014165165.jpg',
          title: '运动相关',
          description: '健康生活，运动无限'
        }
      ],
      categories: {
        '1': '数码科技',
        '2': '生活用品',
        '3': '运动相关',
        '4': '图书笔记',
        '5': '公告'
      },
      tabs: [
        { name: '0', label: '全部', icon: 'el-icon-s-grid' },
        { name: '1', label: '数码科技', icon: 'el-icon-mobile-phone' },
        { name: '2', label: '生活用品', icon: 'el-icon-toilet-paper' },
        { name: '3', label: '运动相关', icon: 'el-icon-basketball' },
        { name: '4', label: '图书笔记', icon: 'el-icon-notebook-2' },
        { name: '5', label: '公告展示', icon: 'el-icon-bell' }
      ]
    };
  },

  // async pay(){
  //   await this.$store.dispatch('order/reqPay', {
  //     id:this.orederId,
  //     orderStatus: 1,
  //     paymentStatus: 1,
  //     paymentWay:'支付宝',
  //     idleItem:{
  //       idleName: this.orderProdductInfo.idleName
  //     }
  //   }).then(res => {
  //     console.log('订单更新返回结果:', res);
  //     this.$message.success('支付成功')
  //   })
  // },
  created() {
    this.findIdleTiem(1)
    this.getRecommendedItems()
  },
  watch:{
    $route(to,from){
      this.labelName=to.query.labelName;
      let val=parseInt(to.query.page)?parseInt(to.query.page):1;
      this.currentPage=parseInt(to.query.page)?parseInt(to.query.page):1;
      this.findIdleTiem(val);
    }
  },
  methods: {
    switchTab(tabName) {
      this.labelName = tabName;
      this.$router.replace({query: {page: 1, labelName: this.labelName}});
    },
    findIdleTiem(page){
      const loading = this.$loading({
        lock: true,
        text: '加载数据中',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      if(this.labelName>0){
        this.$api.findIdleTiemByLable({
          idleLabel:this.labelName,
          page: page,
          nums: 9
        }).then(res => {
          console.log(res);
          let list = res.data.list;
          for (let i = 0; i < list.length; i++) {
            list[i].timeStr = list[i].releaseTime.substring(0, 10) + " " + list[i].releaseTime.substring(11, 19);
            let pictureList = JSON.parse(list[i].pictureList);
            list[i].imgUrl = pictureList.length > 0 ? pictureList[0] : '';
          }
          this.idleList = list;
          this.totalItem=res.data.count;
          console.log(this.totalItem);
        }).catch(e => {
          console.log(e)
          this.$message.error('获取数据失败，请稍后重试');
        }).finally(()=>{
          loading.close();
        })
      }else{
        this.$api.findIdleTiem({
          page: page,
          nums: 9
        }).then(res => {
          console.log(res);
          let list = res.data.list;
          for (let i = 0; i < list.length; i++) {
            list[i].timeStr = list[i].releaseTime.substring(0, 10) + " " + list[i].releaseTime.substring(11, 19);
            let pictureList = JSON.parse(list[i].pictureList);
            list[i].imgUrl = pictureList.length > 0 ? pictureList[0] : '';
          }
          this.idleList = list;
          this.totalItem=res.data.count;
          console.log(this.totalItem);
        }).catch(e => {
          console.log(e)
          this.$message.error('获取数据失败，请稍后重试');
        }).finally(()=>{
          loading.close();
        })
      }
    },
    handleClick(tab, event) {
      console.log(this.labelName);
      this.$router.replace({query: {page: 1,labelName:this.labelName}});
    },
    handleCurrentChange(val) {
      console.log(`当前页: ${val}`);
      this.$router.replace({query: {page: val,labelName:this.labelName}});
    },
    toDetails(idle) {
      this.$router.push({path: '/details', query: {id: idle.id}});
    },
    getItemCategory(label) {
      return this.categories[label] || '';
    },
    getRecommendedItems() {
      // 获取用户ID（这里需要根据实际情况获取，暂时使用默认值1）
      const userId = 1; // 实际项目中应该从localStorage或store中获取
      
      const loading = this.$loading({
        lock: true,
        text: '加载推荐数据中',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      
      this.$api.getUserRecommendations({
        userId: userId,
        limit: 4
      }).then(res => {
        console.log('推荐商品数据:', res);
        if (res.data && res.data.length > 0) {
          // 处理推荐商品数据
          const processedItems = res.data.map(item => {
            return {
              ...item,
              timeStr: item.releaseTime ? (item.releaseTime.substring(0, 10) + " " + item.releaseTime.substring(11, 19)) : '',
              imgUrl: item.pictureList ? JSON.parse(item.pictureList)[0] : '',
              user: {
                nickname: item.user ? item.user.nickname : '未知用户',
                avatar: item.user ? item.user.avatar : 'http://localhost:8080/image?imageName=file164689495865510061.png'
              }
            };
          });
          this.recommendedItems = processedItems;
        } else {
          // 如果API返回空数据，使用默认推荐数据
          this.useDefaultRecommendations();
        }
      }).catch(e => {
        console.log('获取推荐数据失败:', e);
        // 如果API调用失败，使用默认推荐数据
        this.useDefaultRecommendations();
      }).finally(() => {
        loading.close();
      });
    },
    useDefaultRecommendations() {
      // 默认推荐数据
      const defaultRecommendedItems = [
        {
          id: 1,
          idleName: '苹果MacBook',
          idlePrice: 999,
          idleLabel: '1',
          idlePlace: '图书馆',
          releaseTime: '2024-01-15 10:30:00',
          pictureList: '["http://localhost:8080/image?imageName=file16518892482061016image.jpg"]',
          user: {
            nickname: '娜娜',
            avatar: 'http://localhost:8080/image?imageName=file1726468312095100320230415081411_f2e46.thumb.400_0.jpg'
          }
        },
        {
          id: 2,
          idleName: '几乎全新蓝白色机械键盘',
          idlePrice: 199,
          idleLabel: '1',
          idlePlace: '教学楼',
          releaseTime: '2024-01-14 14:20:00',
          pictureList: '["http://localhost:8080/image?imageName=file16469607002831004jlkj.jpg"]',
          user: {
            nickname: '李佳伟',
            avatar: 'http://localhost:8080/image?imageName=file17264683773801005OIP-C.jpg'
          }
        },
        {
          id: 3,
          idleName: '史记等中国经典书籍',
          idlePrice: 30,
          idleLabel: '4',
          idlePlace: '宿舍楼',
          releaseTime: '2024-01-13 09:15:00',
          pictureList: '["http://localhost:8080/image?imageName=file16518885783071010书234asdf.jfif"]',
          user: {
            nickname: '山山',
            avatar: 'http://localhost:8080/image?imageName=file17244067281701002R-C.jpg'
          }
        },
        {
          id: 4,
          idleName: '羽毛球拍',
          idlePrice: 99,
          idleLabel: '3',
          idlePlace: '体育馆',
          releaseTime: '2024-01-12 16:45:00',
          pictureList: '["http://localhost:8080/image?imageName=file16468992372591015f.jpg"]',
          user: {
            nickname: '宣化街',
            avatar: 'http://localhost:8080/image?imageName=file1726468351394100420204823154758937.jpg'
          }
        }
      ];
      
      // 处理默认数据
      const processedItems = defaultRecommendedItems.map(item => {
        return {
          ...item,
          timeStr: item.releaseTime.substring(0, 10) + " " + item.releaseTime.substring(11, 19),
          imgUrl: JSON.parse(item.pictureList)[0]
        };
      });
      
      this.recommendedItems = processedItems;
    }
  },
  async pay(){
    await this.$store.dispatch('order/reqPay', {
      id:this.orederId,
      orderStatus: 1,
      paymentStatus: 1,
      paymentWay:'支付宝',
      idleItem:{
        idleName: this.orderProdductInfo.idleName
      }
    }).then(res => {
      console.log('订单更新返回结果:', res);
      this.$message.success('支付成功')
    })
  }
}
</script>

<style scoped>
.page-header {
  padding: 20px 0 40px;
  background: #e7c69a;
  text-align: center;
  border-bottom: 1px solid #f0f2f5;
}

.header-content {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 10px;
  letter-spacing: -0.5px;
}

.page-description {
  font-size: 16px;
  color: #666;
  margin: 0;
  line-height: 1.6;
}

.carousel-section {
  padding: 20px;
  background: #ffffff;
  margin-bottom: 20px;
}

.carousel-section /deep/ .el-carousel__container {
  position: relative;
}

.carousel-section /deep/ .el-carousel__item {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.carousel-section /deep/ .el-carousel__item.is-active {
  transform: scale(1.05);
  z-index: 2;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8), rgba(0, 0, 0, 0));
  color: #ffffff;
  padding: 60px 20px 20px;
  text-align: center;
}

.carousel-caption h3 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.carousel-caption p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.carousel-section /deep/ .el-carousel__arrow {
  background: rgba(255, 255, 255, 0.9);
  color: #333;
  border: none;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.carousel-section /deep/ .el-carousel__arrow:hover {
  background: #ffffff;
  color: #1890ff;
}

.carousel-section /deep/ .el-carousel__indicators {
  bottom: 20px;
}

.carousel-section /deep/ .el-carousel__indicator {
  background: rgba(255, 255, 255, 0.5);
  width: 8px;
  height: 8px;
  border-radius: 4px;
}

.carousel-section /deep/ .el-carousel__indicator.is-active {
  background: #ffffff;
  width: 24px;
}

.category-section {
  padding: 0 20px 30px;
  background: #ffffff;
}

.category-tabs {
  display: flex;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
  max-width: 800px;
  margin: 0 auto;
}

.tab-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  border-radius: 25px;
  background: #f8f9fa;
  color: #666;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.tab-item:hover {
  background: #e9ecef;
  color: #333;
}

.tab-item.active {
  background: #1890ff;
  color: #ffffff;
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.2);
}

.tab-item i {
  margin-right: 6px;
  font-size: 16px;
}

.items-container {
  padding: 0 20px 40px;
  background: #f8f9fa;
  min-height: 500px;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.item-card {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid #f0f0f0;
}

.item-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: #e0e0e0;
}

.item-image-container {
  position: relative;
  height: 200px;
  overflow: hidden;
  background: #f8f9fa;
}

.item-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.item-card:hover .item-image {
  transform: scale(1.05);
}

.item-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(255, 255, 255, 0.95);
  color: #1890ff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(24, 144, 255, 0.1);
}

.item-price-tag {
  position: absolute;
  bottom: 12px;
  left: 12px;
  background: #ff4d4f;
  color: #ffffff;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 700;
}

.item-content {
  padding: 20px;
}

.item-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 16px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}

.item-location,
.item-time {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #666;
}

.item-location i,
.item-time i {
  margin-right: 6px;
  color: #999;
}

.user-section {
  display: flex;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.user-avatar {
  border: 2px solid #f0f0f0;
}

.user-details {
  margin-left: 12px;
  flex: 1;
}

.user-nickname {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.user-status {
  font-size: 12px;
  color: #52c41a;
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 40px 0 20px;
  background: #f8f9fa;
}

.image-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f8f9fa;
  color: #bfbfbf;
  font-size: 14px;
}

.image-slot i {
  font-size: 32px;
  margin-bottom: 8px;
  opacity: 0.5;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: #ffffff;
  border-radius: 16px;
  margin: 20px auto;
  max-width: 400px;
}

.empty-icon-wrapper {
  width: 80px;
  height: 80px;
  background: #f8f9fa;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
}

.empty-icon-wrapper i {
  font-size: 36px;
  color: #bfbfbf;
}

.empty-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

/* 猜你喜欢样式 */
.recommendation-section {
  padding: 40px 20px;
  background: #ffffff;
  margin-top: 20px;
}

.section-header {
  text-align: center;
  margin-bottom: 32px;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.section-title i {
  color: #ff4d4f;
  font-size: 20px;
}

.section-desc {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.recommendation-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .recommendation-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 16px;
  }
  
  .section-title {
    font-size: 20px;
  }
  
  .recommendation-section {
    padding: 30px 16px;
  }
}
</style>
