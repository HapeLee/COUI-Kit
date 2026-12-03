# Agent Note: 无边框输入行与前置下拉触发器

Status: implemented

## Problem

页面表单输入（以一加 15 `PLK110_17.0.1.201(CN01)` 联系人 `17.31.6` 新建页和日历 `17.6.30` 编辑页为基准）同时存在三类高频形态：单行输入卡片、同卡可展开多行输入（如姓名收起 1 行 ↔ 展开 5 行，带缩进分隔线与首行图标），以及带前置类型选择器的输入行（如 `手机 ▼ | 号码` 搭配弹出菜单与自定义标签弹窗）。

此前库内只有顶部常驻搜索胶囊、底部玻璃消息输入栏和输入型弹窗，缺少可与 `Group`、`Divider`、`Menu` 正交组合的页面输入原语；若把卡片外壳焊死在输入框内部，则无法在一张分组卡片里组合多行展开字段、动态增删行或与 `Item` 混排。

## Decision

新增 `com.itos.coui.textfield`，按原厂分层拆为两个正交公开入口与组件族预设，均只依赖 Foundation 与 COUI 核心（API 31+，无背景采样与材质依赖）：

- **[TextField](../../../../coui/src/main/java/com/itos/coui/textfield/TextField.kt)（无边框输入行）**：
  - 不绘制圆角卡片背景，默认放进 [Group](../../../../coui/src/main/java/com/itos/coui/layout/CouiPageComponents.kt) 与同页卡片统一呈现，也可通过外部 Modifier 独立加背景/圆角。对应联系人 `17.31.6` 中 `SelectedCardView` 外壳 + 内部 `background = null` 的 `COUIEditText` 分层。
  - 提供两套重载：`value: String` + `onValueChange` 覆盖常规受控表单；`state: TextFieldState` 覆盖编辑事务、选区控制、撤销栈及 `inputTransformation` / `outputTransformation`。两套重载统一以 `minLines: Int = 1` 与 `maxLines: Int = minLines` 控制单/多行（两者均为 `1` 自动走单行，任一大于 `1` 自动切多行并映射到 Foundation `singleLine` / `TextFieldLineLimits`），避免 `singleLine` 与行数参数冲突及额外导入。
  - 提供 `placeholder`、`leading`、`prefix`、`trailing` 槽位。聚焦仅由光标体现，不画描边、不改底色、不提供浮动标签动画；单行时垂直留白放在文本区，使 `prefix` 与 `trailing` 按钮在 `52dp` 行高内保留充足点击区，多行时槽位与首行顶部对齐。
  - `placeholder` 同时写入编辑节点 `hintText` 语义（视觉占位节点隐藏语义，防止 TalkBack 重复朗读）；空态按 `VisualTransformation` / `OutputTransformation` 变换后的可见文本判定，状态重载对变换结果按 `(state.text, outputTransformation)` 缓存。`enabled` 切换为 `false` 时主动收起键盘并清除已有焦点。
- **[TextFieldSelector](../../../../coui/src/main/java/com/itos/coui/textfield/TextFieldSelector.kt)（前置下拉触发器）**：
  - 对应联系人 `17.31.6` `SpinnerView`（`edit_spinner.xml`、`pb_ic_expander_minimized.xml`、`pb_ic_editor_vertical_divider.xml`）：高度对齐 `52dp` 行高、文案 `37dp..105dp` 单行省略、`24dp` 实心倒三角 `400ms` `CubicBezier(0.133, 0, 0.3, 1)` 旋转 `180°`、`1dp × 14dp` 竖向分隔线（浅 `#29000000` / 深 `#40FFFFFF`）；整块文案与倒三角共享点击，圆形按压/展开遮罩仅绘制在倒三角图标上。
  - 仅承担触发区外观与 `Role.DropdownList` 点击反馈，不持有选项列表或弹窗；同步公开 [rememberCouiMenuAnchor(horizontalMargin)](../../../../coui/src/main/java/com/itos/coui/menu/CouiMenuAnchor.kt) 复用既有的按钮居中锚点并在 `CouiMenuPositionProvider` 支持叠加 `offset`，默认 `DpOffset.Zero` 即可按原厂 `PopupMenuLocateHelper` 规则居中于选择器、约束在 `16dp` 卡片边距内并距锚点 `8dp`（空间不足时自动上翻或回顶覆盖）。
- **[CouiTextFieldDefaults](../../../../coui/src/main/java/com/itos/coui/textfield/CouiTextFieldDefaults.kt) 与 `CouiTextFieldColors`**：
  - 配色持有 `text` / `placeholder` / `cursor` / `disabled` 四个角色，由 `CouiTheme.colorSchemeFor(dark)` 解析；不绑定 `CouiPageColors`，也不单独暴露冗余的 `cursorBrush`。
  - `textStyle()` 使用 `16sp` Regular `400` 与 `couiLineSpacing(CouiTextKind.ItemTitle)`（对应联系人 `ContactEditorEditTextStyle` `16sp / 1.158`），并读取 `CouiTheme.typography.body.fontFamily` 以跟随 `coui-material3` 与局部 `CouiTheme` 字体；默认 `iconDividerIndent = 52.dp` 对齐带 `24dp` 图标的卡片内 `Divider`。

## Alternatives considered

- **把圆角卡片底色与形状焊死在 `TextField` 内**：单行独立调用少写一层 `Group`，但无法在一张卡片里放多个输入框（展开姓名、公司/职位、同卡多号码）或与 `Item` 混排，也无法复用 `Group` 的组标题、底注与多项首尾 `2dp` 留白规范。
- **在 `TextField` 内置内容驱动的浮动 `label` 与 `useLabelAsPlaceholder`**：原厂联系人与日历卡片均无浮动标签（`COUICardSingleInputView` 仅有静态顶标题，联系人使用无标题 `COUIEditText` + `hint`）；浮动标签引入 `TextMeasurer` 与自定义 `Layout` 会带来额外卡片高度、空态偏上及逐帧重排开销。需要标题时改用 `Group(title = ...)`。
- **保留 `TextFieldValue` 第三套重载并透传 `cursorBrush`、`onTextLayout`**：与 Foundation 推荐的 `TextFieldState` 重叠且扩大公开面，主线 `MessageInputBar` / `InputDialog` 均只按需暴露参数；选区与光标控制统一交给 `TextFieldState`。
- **把下拉菜单与选项列表塞进 `TextField` 参数，或新增专用「展开多输入框」容器**：前者会把 `Menu` 与窗口 `backdrop` 耦合进 API 31 纯输入组件；后者强依赖业务字段拆分/合并规则。拆分 `prefix` 槽位、`TextFieldSelector` 与 `Group` + `Divider` 组合即可覆盖全部形态。

## Consequences

- **收益**：`TextField` 保持轻量无状态装配，与 `Group`、`Item`、`Divider`、`Footer`、`Menu`、`InputDialog` 形成统一的正交体系；支持单行卡、可展开多行卡、前置选择器卡与多行状态编辑，字体与配色均随主题自动联动。
- **代价**：单行表单卡片需外包一层 `Group`（脱离 `Group` 时由调用方通过 Modifier 加圆角与底色）；禁用含 `TextFieldSelector` 的输入行时，宿主需同步给槽位内的触发器传入 `enabled = false`。
- **原厂对照与待验收项**：联系人 `17.31.6` 静态证据覆盖 `StructuredNameEditorView`、`TextFieldsEditorView`、`SpinnerView` 及 `COUIEditText` / `COUICardSingleInputView` / `COUICardMultiInputView`；联系人聚焦空卡时 `267ms` 交叉淡入前置选择器与多行地址 `19dp` 留白属于业务层策略，未写入组件默认行为。本轮未执行 Android 构建与真机操作，键盘避让、TalkBack `hintText` 朗读、`Menu` 锚点定位及 `coui-material3` 字体渲染需设备验收。

## Existing-note audit

- [设置式组件、常驻搜索与折叠顶栏](2026-11-01-secondary-page-primitives.md)：部分重叠，共享 `Group`、`Divider`、`Footer` 与 `CouiColorScheme` 页面卡片体系，不修改其决定。
- [输入型弹窗](2026-10-27-coui-input-dialog-preset.md)：部分重叠，同为 Foundation `BasicTextField` 承载且在自定义标签场景由宿主组合使用；弹窗 `15sp` 排版与页面输入 `16sp` 各自独立。
- [底部消息输入栏](2026-11-14-message-input-bar.md)：部分重叠，对齐其 `CouiTheme.typography.body.fontFamily` 字体接入与禁用态清焦策略；页面输入行统一用 `minLines` / `maxLines` 简化表单调用，消息输入栏仍独占底部玻璃材质与渐变遮罩链路。
