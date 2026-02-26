## 1. Fragment 사용법

React 컴포넌트는 반드시 **하나의 루트 엘리먼트**를 반환해야 함  
But 불필요한 `<div>`로 감싸면 DOM 구조가 지저분해짐 => **Fragment**를 쓰면 실제 DOM에 아무것도 추가하지 않고 여러 엘리먼트를 묶을 수 있음!!

### 방법 1: `<Fragment>` 컴포넌트

```jsx
import { useState, Fragment } from 'react';

function App() {
  return (
    <Fragment>
      <Header />
      <main>
        ...
      </main>
    </Fragment>
  );
}
```

### 방법 2: 단축 문법 `<>` (더 많이 씀)

```jsx
function App() {
  return (
    <>
      <Header />
      <main>
        ...
      </main>
    </>
  );
}
```

> 둘 다 동일하게 동작 -> 실무에서는 `<>` 단축 문법을 더 많이 사용 
> 단, `key` prop이 필요한 경우엔 `<Fragment key={...}>` 를 써야 함

---

## 2. 기능별로 컴포넌트 분리하기

`App.jsx` 하나에 모든 로직을 넣으면 코드가 길어지고 관리가 어려워짐
**기능(Feature) 단위**로 컴포넌트를 분리하면 유지보수가 쉬워지고, **State도 각 컴포넌트에서 관리** 가능

### 분리 전 구조 (App.jsx에 다 때려박기)

```jsx
// App.jsx - 너무 뚱뚱함
function App() {
  const [selectedTopic, setSelectedTopic] = useState(); // state도 App에 있음

  return (
    <>
      <Header />
      <main>
        <section id="core-concepts">...</section>
        <section id="examples">...</section>  {/* 탭 로직도 여기에 */}
      </main>
    </>
  );
}
```

### 분리 후 구조

```
src/
├── components/
│   ├── Header/
│   │   └── Header.jsx
│   ├── CoreConcept.jsx
│   ├── CoreConcepts.jsx   ← 새로 분리
│   ├── Examples.jsx       ← 새로 분리 (State도 여기로!)
│   └── TabButton.jsx
├── App.jsx
└── data.js
```

```jsx
// App.jsx - 깔끔!
import Header from './components/Header/Header.jsx';
import CoreConcepts from './components/CoreConcepts.jsx';
import Examples from './components/Examples.jsx';

function App() {
  return (
    <>
      <Header />
      <main>
        <CoreConcepts />
        <Examples />
      </main>
    </>
  );
}

export default App;
```

```jsx
// CoreConcepts.jsx
import CoreConcept from "./CoreConcept.jsx";
import { CORE_CONCEPTS } from "../data.js";

export default function CoreConcepts() {
  return (
    <section id="core-concepts">
      <h2>Core Concepts</h2>
      <ul>
        {CORE_CONCEPTS.map((conceptItem) => (
          <CoreConcept key={conceptItem.title} {...conceptItem} />
        ))}
      </ul>
    </section>
  );
}
```

```jsx
// Examples.jsx - selectedTopic State가 여기로 내려옴
import { useState } from "react";
import TabButton from './TabButton.jsx';
import { EXAMPLES } from "../data.js";

export default function Examples() {
  const [selectedTopic, setSelectedTopic] = useState();

  function handleSelect(selectedButton) {
    setSelectedTopic(selectedButton);
  }

  let tabContent = <p>Please select a topic.</p>;

  if (selectedTopic) {
    tabContent = (
      <div id="tab-content">
        <h3>{EXAMPLES[selectedTopic].title}</h3>
        <p>{EXAMPLES[selectedTopic].description}</p>
        <pre>
          <code>{EXAMPLES[selectedTopic].code}</code>
        </pre>
      </div>
    );
  }

  return (
    <section id="examples">
      <h2>Examples</h2>
      <menu>
        <TabButton isSelected={selectedTopic === 'components'} onSelect={() => handleSelect('components')}>
          Components
        </TabButton>
        <TabButton isSelected={selectedTopic === 'jsx'} onSelect={() => handleSelect('jsx')}>
          JSX
        </TabButton>
        <TabButton isSelected={selectedTopic === 'props'} onSelect={() => handleSelect('props')}>
          Props
        </TabButton>
        <TabButton isSelected={selectedTopic === 'state'} onSelect={() => handleSelect('state')}>
          State
        </TabButton>
      </menu>
      {tabContent}
    </section>
  );
}
```

> **State는 그것을 필요로 하는 컴포넌트 가장 가까운 곳에 두는 게 원칙!**  
> `selectedTopic`은 `Examples` 안에서만 쓰이므로 `App`이 아닌 `Examples`에 둠

---

## 3. 감싸는 컴포넌트에 Props 전달하기

재사용 가능한 래퍼(Wrapper) 컴포넌트를 만들 때, 내부 HTML 요소에 외부에서 받은 props를 그대로 넘겨줘야 하는 경우 있음

### `id`, `className` 등이 전달 안 됨

```jsx
// title, children만 받고 나머지 props는 무시됨
export default function Section({ title, children }) {
  return (
    <section>   {/* id, className 등이 여기에 전달 안 됨! */}
      <h3>{title}</h3>
      {children}
    </section>
  );
}

// 사용할 때 id를 전달해도
<Section title="Examples" id="examples">  {/* id가 실제 <section>에 안 붙음 */}
```

### Rest Props(`...props`)로 나머지 전달

```jsx
// ...props로 나머지 속성을 모아서 그대로 전달
export default function Section({ title, children, ...props }) {
  return (
    <section {...props}>   {/* id, className 등이 여기에 전달됨! */}
      <h3>{title}</h3>
      {children}
    </section>
  );
}
```

```jsx
// TabButton도 동일한 패턴 적용
export default function TabButton({ children, isSelected, ...props }) {
  return (
    <li>
      <button className={isSelected ? 'active' : undefined} {...props}>
        {children}
      </button>
    </li>
  );
}

// 사용 시 onClick을 넘기면 ...props에 포함되어 button으로 전달됨
<TabButton isSelected={...} onClick={() => handleSelect('jsx')}>
  JSX
</TabButton>
```

> 이 패턴을 **Forwarded Props** 또는 **Proxy Props** 패턴이라고 함 
> 내가 직접 쓸 props만 꺼내고, 나머지(`...props`)는 내부 요소로 통째로 넘기는 방식

---

## 4. 여러 JSX 슬롯 활용하기

`children`은 컴포넌트 태그 사이에 들어오는 JSX를 받는 기본 슬롯  
But **여러 개의 JSX 조각**을 서로 다른 위치에 넣어야 할 때는 **prop으로 JSX를 직접 전달**

### ex) Tabs 컴포넌트

버튼 영역과 콘텐츠 영역을 분리해서 관리하고 싶을 때:

```jsx
// Tabs.jsx
export default function Tabs({ children, buttons }) {
  return (
    <>
      <menu>
        {buttons}   {/* 버튼 JSX가 여기에 */}
      </menu>
      {children}    {/* 콘텐츠 JSX가 여기에 */}
    </>
  );
}
```

```jsx
// Examples.jsx - Tabs에 두 개의 슬롯을 채워서 전달
return (
  <Section title="Examples" id="examples">
    <Tabs
      buttons={
        <>
          <TabButton isSelected={selectedTopic === 'components'} onClick={() => handleSelect('components')}>
            Components
          </TabButton>
          <TabButton isSelected={selectedTopic === 'jsx'} onClick={() => handleSelect('jsx')}>
            JSX
          </TabButton>
          <TabButton isSelected={selectedTopic === 'props'} onClick={() => handleSelect('props')}>
            Props
          </TabButton>
          <TabButton isSelected={selectedTopic === 'state'} onClick={() => handleSelect('state')}>
            State
          </TabButton>
        </>
      }
    >
      {tabContent}  {/* children 슬롯 */}
    </Tabs>
  </Section>
);
```

> `buttons` prop에 `<>...</>` Fragment로 묶은 JSX를 통째로 전달하면,  
> `Tabs` 컴포넌트가 알아서 `<menu>` 안에 배치

---

## 5. 컴포넌트 타입 동적으로 설정하기

래퍼 컴포넌트의 **감싸는 태그 자체를 동적으로 바꾸고 싶을 때** 사용하는 패턴
ex) 상황에 따라 `<menu>` 대신 `<div>`나 다른 커스텀 컴포넌트로 교체하고 싶을 때

```jsx
// Tabs.jsx - ButtonsContainer를 prop으로 받아서 동적으로 사용
export default function Tabs({ children, buttons, ButtonsContainer }) {
  return (
    <>
      <ButtonsContainer>   {/* 전달받은 타입으로 렌더링 */}
        {buttons}
      </ButtonsContainer>
      {children}
    </>
  );
}
```

```jsx
// Examples.jsx - 문자열 "menu" 또는 컴포넌트를 전달
<Tabs
  ButtonsContainer="menu"    // HTML 태그를 문자열로 전달
  // ButtonsContainer={Section}  // 커스텀 컴포넌트도 전달 가능!
  buttons={<>...</>}
>
  {tabContent}
</Tabs>
```

### 주의: 변수명은 반드시 대문자로!

```jsx
// 소문자 prop 이름을 JSX에서 직접 쓰면 HTML 태그로 인식됨
export default function Tabs({ children, buttons, buttonsContainer }) {
  return (
    <buttonsContainer>  {/* React가 HTML 태그로 착각함! */}
      {buttons}
    </buttonsContainer>
  );
}

// 대문자 변수에 담아서 쓰거나, 처음부터 대문자 prop으로 받기
export default function Tabs({ children, buttons, buttonsContainer }) {
  const ButtonsContainer = buttonsContainer;  // 대문자 변수에 담기
  return (
    <ButtonsContainer>   {/* 이제 컴포넌트로 인식 */}
      {buttons}
    </ButtonsContainer>
  );
}

// 또는 처음부터 대문자 prop 이름 사용 (더 깔끔)
export default function Tabs({ children, buttons, ButtonsContainer }) {
  return (
    <ButtonsContainer>
      {buttons}
    </ButtonsContainer>
  );
}
```