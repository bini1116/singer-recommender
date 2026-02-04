#!/bin/bash
# 自动下载并导入 Kaggle Spotify 数据集

echo "=========================================="
echo "Kaggle Spotify 数据集自动下载和导入"
echo "=========================================="

# 检查 kaggle 是否安装
if ! command -v kaggle &> /dev/null; then
    echo "📦 安装 Kaggle CLI..."
    pip3 install kaggle --quiet
fi

# 检查 Kaggle API Token
if [ ! -f ~/.kaggle/kaggle.json ]; then
    echo ""
    echo "⚠️  需要配置 Kaggle API Token"
    echo ""
    echo "步骤："
    echo "1. 访问: https://www.kaggle.com/settings/account"
    echo "2. 滚动到 'API' 部分"
    echo "3. 点击 'Create New API Token'"
    echo "4. 下载 kaggle.json 文件"
    echo "5. 运行以下命令:"
    echo ""
    echo "   mkdir -p ~/.kaggle"
    echo "   mv ~/Downloads/kaggle.json ~/.kaggle/"
    echo "   chmod 600 ~/.kaggle/kaggle.json"
    echo ""
    echo "6. 然后重新运行此脚本"
    echo ""
    exit 1
fi

# 设置权限
chmod 600 ~/.kaggle/kaggle.json

# 切换到 backend 目录
cd /Users/bine/Desktop/歌手推荐系统/backend

# 下载数据集
echo ""
echo "📥 下载 Spotify 数据集..."
kaggle datasets download -d zaheenhamidani/ultimate-spotify-tracks-db

# 解压
echo ""
echo "📦 解压文件..."
unzip -o ultimate-spotify-tracks-db.zip

# 检查文件
if [ -f "SpotifyFeatures.csv" ]; then
    echo ""
    echo "✅ 数据集下载成功！"

    # 显示文件信息
    echo ""
    echo "📊 文件信息:"
    ls -lh SpotifyFeatures.csv

    # 导入数据库
    echo ""
    echo "📥 开始导入数据库..."
    python3 import_kaggle_dataset.py SpotifyFeatures.csv

    # 清理 zip 文件
    echo ""
    echo "🗑️  清理临时文件..."
    rm -f ultimate-spotify-tracks-db.zip

    echo ""
    echo "=========================================="
    echo "✅ 全部完成！"
    echo "=========================================="
else
    echo ""
    echo "❌ 下载失败，请检查网络连接或手动下载"
    echo ""
    echo "手动下载地址:"
    echo "https://www.kaggle.com/datasets/zaheenhamidani/ultimate-spotify-tracks-db"
    exit 1
fi
