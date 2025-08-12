# capacitor-admob

is a plugin to create google admod integration with all its functionalities

## Install

```bash
npm install capacitor-admob
npx cap sync
```

## API

<docgen-index>

* [`echo(...)`](#echo)
* [`initNativeAds(...)`](#initnativeads)
* [`recordClick(...)`](#recordclick)
* [Interfaces](#interfaces)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

### echo(...)

```typescript
echo(options: { value: string; }) => Promise<{ value: string; }>
```

| Param         | Type                            |
| ------------- | ------------------------------- |
| **`options`** | <code>{ value: string; }</code> |

**Returns:** <code>Promise&lt;{ value: string; }&gt;</code>

--------------------


### initNativeAds(...)

```typescript
initNativeAds(options: { idAdd: string; }) => Promise<ResponseInitNativeAdss>
```

| Param         | Type                            |
| ------------- | ------------------------------- |
| **`options`** | <code>{ idAdd: string; }</code> |

**Returns:** <code>Promise&lt;<a href="#responseinitnativeadss">ResponseInitNativeAdss</a>&gt;</code>

--------------------


### recordClick(...)

```typescript
recordClick(options: { adKey: string; }) => Promise<void>
```

| Param         | Type                            |
| ------------- | ------------------------------- |
| **`options`** | <code>{ adKey: string; }</code> |

--------------------


### Interfaces


#### ResponseInitNativeAdss

| Prop               | Type                |
| ------------------ | ------------------- |
| **`adKey`**        | <code>string</code> |
| **`body`**         | <code>string</code> |
| **`callToAction`** | <code>string</code> |
| **`headline`**     | <code>string</code> |
| **`imageUrl`**     | <code>string</code> |
| **`store`**        | <code>string</code> |

</docgen-api>
