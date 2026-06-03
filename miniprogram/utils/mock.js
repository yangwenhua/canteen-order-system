const notices = [
  {
    id: "notice-1",
    title: "本周菜谱已发布",
    date: "2026年1月21日",
    image: "/assets/home/notice-1.png"
  },
  {
    id: "notice-2",
    title: "请按预约时间取餐",
    date: "2026年1月21日",
    image: "/assets/home/notice-2.png"
  },
  {
    id: "notice-3",
    title: "意见反馈通道已开启",
    date: "2026年1月21日",
    image: "/assets/home/notice-3.png"
  }
];

const categories = ["精选套餐", "热销产品", "新品上线", "家常炒菜", "甜品点心", "蔬菜汤汁", "酒水饮品"];

const dishes = [
  {
    id: "dish-1",
    category: "精选套餐",
    name: "荤素搭配套餐",
    description: "蒜香小龙虾是以鲜活小龙虾为主料，荤素搭配营养均衡",
    price: 32,
    image: "/assets/order/dish-package.png"
  },
  {
    id: "dish-2",
    category: "精选套餐",
    name: "牛腱子卤肉",
    description: "卤香浓郁，搭配时蔬和米饭",
    price: 24,
    image: "/assets/order/dish-beef.png"
  },
  {
    id: "dish-3",
    category: "热销产品",
    name: "肉丝面",
    description: "热汤面食，适合早餐预订",
    price: 12,
    image: "/assets/order/dish-secondary.png"
  },
  {
    id: "dish-4",
    category: "新品上线",
    name: "大肉包",
    description: "松软面皮，肉馅鲜香，适合早餐搭配",
    price: 6,
    image: "/assets/order/dish-package.png"
  },
  {
    id: "dish-5",
    category: "家常炒菜",
    name: "家常小炒",
    description: "时令蔬菜搭配肉片，口味家常",
    price: 18,
    image: "/assets/order/dish-beef.png"
  },
  {
    id: "dish-6",
    category: "甜品点心",
    name: "南瓜粥",
    description: "香甜软糯，营养暖胃",
    price: 8,
    image: "/assets/order/dish-secondary.png"
  },
  {
    id: "dish-7",
    category: "蔬菜汤汁",
    name: "蔬菜汤",
    description: "清爽汤汁，搭配套餐更均衡",
    price: 5,
    image: "/assets/order/dish-package.png"
  },
  {
    id: "dish-8",
    category: "酒水饮品",
    name: "鲜榨豆浆",
    description: "现磨豆香，冷热可选",
    price: 4,
    image: "/assets/order/dish-secondary.png"
  }
];

const weekDays = [
  { week: "周一", day: "09" },
  { week: "周二", day: "10" },
  { week: "周三", day: "11", active: true },
  { week: "周四", day: "12" },
  { week: "周五", day: "13" },
  { week: "周六", day: "14" },
  { week: "周日", day: "15" }
];

module.exports = {
  notices,
  categories,
  dishes,
  weekDays
};
