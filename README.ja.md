# Diceritain

DiceritainはKotlinで作られたAndroidアプリで、Dicoding Story APIを利用してユーザーがストーリーを共有し、他の人のストーリーを閲覧できます。MVVMアーキテクチャに従い、Coroutines、DataStore、Paging 3、Room、Google Mapsなど最新のAndroid技術を活用しています。ユーザーは登録とログイン、写真と位置情報付きのストーリー投稿、オフライン対応のフィード閲覧、地図上でのストーリー探索、テーマとアプリ言語の切り替え、ホーム画面ウィジェットで最近の投稿の確認ができます。

## 特徴

- 👤 Dicoding Story APIへの登録とログイン
- 📰 オフラインキャッシュ対応のコミュニティストーリー無限スクロール
- 🔎 位置情報を含む各ストーリーの詳細表示
- 📷 カメラまたはギャラリーからの写真と任意の位置情報付きストーリー投稿
- 🗺️ インタラクティブな地図でストーリーの位置を探索し、地図タイプを切り替え
- ⚙️ ダークモード切り替えと多言語対応（英語、インドネシア語、韓国語、日本語、中国語）
- 🏠 最近のストーリーを表示するホーム画面ウィジェット

## 技術スタック

- **言語**: Kotlin
- **アーキテクチャ**: MVVM (Model-View-ViewModel)
- **非同期処理**: Coroutines, LiveData
- **ネットワーキング**: Retrofit, OkHttp, Dicoding Story API
- **永続化**: DataStore（セッションと設定）、Room（オフラインキャッシュ）
- **ページング**: Paging 3 と RemoteMediator
- **地図 & 位置情報**: Google Maps、Play Services Location、Geocoder
- **UIコンポーネント**: RecyclerView、View Binding、Material Components、AppWidget
- **画像読み込み**: Glide

## スクリーンショット
<details><summary><b>ライトモードのスクリーンショット</b></summary>
<br>
  <table>
    <tr>
      <th>ログインページ</th>
      <th>登録ページ</th>
      <th>ホームページ</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/6066768d-0a61-4562-8f8d-7e9c50975eab" width="300" alt="ログインページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/abfcdb56-1ba6-4236-b8f0-b44f5e56755f" width="300" alt="登録ページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/fa006d2b-9c4c-413e-8443-410c35299bf7" width="300" alt="ホームページ" /></td>
    </tr>
    <tr>
      <th>詳細ページ</th>
      <th>アップロードページ</th>
      <th>設定ページ</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/f5a3788a-3df1-44a0-92be-e6b7397019f3" width="300" alt="ストーリー詳細ページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/41179cd1-de61-4aaa-9935-be9dacd7d9ec" width="300" alt="ストーリーのアップロードページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/537830b1-dafa-4ad3-91ad-acd813f5051b" width="300" alt="設定ページ" /></td>
    </tr>
    <tr>
      <th>マップページ</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/cff667aa-0190-4cfe-9500-df0327d26f79" width="300" alt="マップページ" /></td>
    </tr>
  </table>
</details>
<details><summary><b>ダークモードのスクリーンショット</b></summary>
<br>
  <table>
    <tr>
      <th>ログインページ</th>
      <th>登録ページ</th>
      <th>ホームページ</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/82ddbee9-1149-4dfe-91e4-db7a66ebff99" width="300" alt="ログインページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/9d14adf2-2431-4cbb-a1d8-0847b26e0b6c" width="300" alt="登録ページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/95ab7bdc-81ec-4a7e-9847-21f351550209" width="300" alt="ホームページ" /></td>
    </tr>
    <tr>
      <th>詳細ページ</th>
      <th>アップロードページ</th>
      <th>設定ページ</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/ce15d277-c410-4887-8f41-c23a23012090" width="300" alt="ストーリー詳細ページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/b842ce88-4853-4c23-9fb0-d068de0d4081" width="300" alt="ストーリーのアップロードページ" /></td>
      <td><img src="https://github.com/user-attachments/assets/6985686b-765d-4178-988b-34b7af57f550" width="300" alt="設定ページ" /></td>
    </tr>
    <tr>
      <th>マップページ</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/c15f2a6d-13a4-4ad2-a75b-a44cf2b865d1" width="300" alt="マップページ" /></td>
    </tr>
  </table>
</details>

## 前提条件

- **Android Studio**（最新の安定版推奨）
- **Git**（リポジトリのクローン用）

## 始め方

1. リポジトリをクローン:

   ```bash
   git clone https://github.com/khw315/Diceritain.git
   ```

2. Android Studioでプロジェクトを開く:
   - Android Studioを起動
   - *Open an existing Android Studio project*を選択
   - クローンしたリポジトリのディレクトリを選択

3. プロジェクトをビルド:
   - Android Studioが自動でビルドを試みます
   - 実行されない場合は `Build > Make Project` を選択

4. アプリを実行:
   - Androidデバイスを接続するかエミュレータを使用
   - Runボタンをクリックしてアプリを起動

## アプリ構成

- **ログイン & 登録**: アカウントでサービスにアクセス
- **ストーリー一覧**: 無限スクロールとオフラインキャッシュで他ユーザーのストーリーを閲覧
- **ストーリー詳細**: 写真、説明、位置情報を含むストーリーを閲覧
- **ストーリー投稿**: カメラまたはギャラリーの写真に現在位置を付けて新しいストーリーを投稿
- **地図**: Google Mapsでストーリーの位置を表示し、地図タイプを選択
- **設定**: ダークモード、アプリ言語の切り替え、ログアウト
- **ホーム画面ウィジェット**: 最近のストーリーをウィジェットで表示

## ライセンス

このプロジェクトは **MITライセンス** の下で配布されています。詳細は [LICENSE](./LICENSE) ファイルを参照してください。

## 連絡先

質問やフィードバックは [email](mailto:contact@alfaisal.my.id) または [LinkedIn](https://www.linkedin.com/in/fafr/) からご連絡ください。

英語版は [README.md](./README.md)、韓国語版は [README.ko.md](./README.ko.md) を参照してください。

