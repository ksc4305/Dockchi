## 1. Props로 컴포넌트 재사용하기

컴포넌트에 **props**를 전달해서 같은 컴포넌트를 다양한 데이터로 재사용할 수 있음

```jsx
function CoreConcept(props) {
  return (
    <li>
      <img src={props.img} alt={props.title} />
      <h3>{props.title}</h3>
      <p>{props.description}</p>
    </li>
  );
}

function App() {
  return (
    <ul>
      <CoreConcept
        title="Components"
        description="The core UI"
        img={componentsImg}
      />
      <CoreConcept title="Props" />
    </ul>
  );
}
```

> props를 전달하지 않으면 `undefined`가 되니 주의!

---

## 2. 다양한 Props 문법

Props를 다루는 방법은 여러 가지 -> 상황에 맞게 골라 쓰면 됨

### 구조 분해 할당 (Destructuring)

```jsx
// props 객체 전체 대신 필요한 값만 꺼내 쓰기
function CoreConcept({ title, description, image }) {
  return (
    <li>
      <img src={image} alt={title} />
      <h3>{title}</h3>
      <p>{description}</p>
    </li>
  );
}
```

### 스프레드 연산자로 Props 전달

```jsx
// 이렇게 하나씩 전달하는 대신
<CoreConcept
  title={CORE_CONCEPTS[0].title}
  description={CORE_CONCEPTS[0].description}
  image={CORE_CONCEPTS[0].image}
/>

// 스프레드로 한 번에!
<CoreConcept {...CORE_CONCEPTS[0]} />
```

### 단일 객체 Props로 전달

```jsx
// 컴포넌트 사용 시
<CoreConcept concept={CORE_CONCEPTS[0]} />

// 컴포넌트 내부에서
function CoreConcept({ concept }) {
  const { title, description, image } = concept;
  // ...
}
```

### Rest Props로 그룹화

```jsx
// 여러 props를 한 객체로 합치기
function CoreConcept({ ...concept }) {
  // concept.title, concept.description 등으로 접근
}
```

### Props 기본값 설정

```jsx
// type을 전달하지 않으면 "submit"이 기본값
function Button({ caption, type = "submit" }) {
  return <button type={type}>{caption}</button>;
}
```

---

## 3. 함수를 Props 값으로 전달하기

이벤트 핸들러 함수를 props로 넘겨서 자식 컴포넌트에서 실행할 수 있음

```jsx
// App.jsx
function App() {
  function handleSelect() {
    console.log('버튼 클릭됨!');
  }

  return (
    <TabButton onSelect={handleSelect}>Components</TabButton>
  );
}
```

```jsx
// TabButton.jsx
export default function TabButton({ children, onSelect }) {
  return (
    <li>
      <button onClick={onSelect}>{children}</button>
    </li>
  );
}
```

> `onClick={onSelect()}` 이 아니라 `onClick={onSelect}` 로 써야 됨!  
> 괄호를 붙이면 렌더링 시점에 즉시 실행

---

## 4. 이벤트 핸들러에 커스텀 인자 전달하기

핸들러에 인자를 넘기고 싶을 때는 **화살표 함수**로 감싸면 됨

```jsx
// App.jsx
function App() {
  function handleSelect(selectedButton) {
    // 'components', 'jsx', 'props', 'state' 중 하나가 넘어옴
    console.log(selectedButton);
  }

  return (
    <menu>
      <TabButton onSelect={() => handleSelect('components')}>
        Components
      </TabButton>
      <TabButton onSelect={() => handleSelect('jsx')}>
        JSX
      </TabButton>
      <TabButton onSelect={() => handleSelect('props')}>
        Props
      </TabButton>
      <TabButton onSelect={() => handleSelect('state')}>
        State
      </TabButton>
    </menu>
  );
}
```

---

## 5. State 관리 & useState Hook

### 왜 일반 변수로는 UI가 업데이트 안 될까?

```jsx
// 이렇게 하면 변수는 바뀌지만 UI는 안 바뀜!
function App() {
  let tabContent = 'Please click a button';

  function handleSelect(selectedButton) {
    tabContent = selectedButton; // 값은 바뀌지만...
    // React는 이 변화를 감지 못함!
  }

  return <p>{tabContent}</p>; // 항상 초기값만 표시됨
}
```

React는 **상태(State)가 바뀔 때만** 컴포넌트를 다시 렌더링 
일반 변수 변경은 React가 감지 X

### useState Hook 사용법

```jsx
import { useState } from 'react';

function App() {
  // [현재 상태값, 상태 업데이트 함수] = useState(초기값)
  const [selectedTopic, setSelectedTopic] = useState('components');

  function handleSelect(selectedButton) {
    setSelectedTopic(selectedButton); // 상태 업데이트 → 리렌더링 발생!
  }

  return (
    <div>
      <menu>
        <TabButton onSelect={() => handleSelect('components')}>Components</TabButton>
        <TabButton onSelect={() => handleSelect('jsx')}>JSX</TabButton>
      </menu>
      <p>{selectedTopic}</p> {/* 상태가 바뀌면 자동으로 업데이트 */}
    </div>
  );
}
```

### Hooks 규칙 (Rules of Hooks)

1. **컴포넌트 함수 내부에서만** 호출
2. **최상위 레벨에서만** 호출 (if문, 반복문 안에서 호출 X)

```jsx
// 올바른 사용
function App() {
  const [val, setVal] = useState(0);
}

// 잘못된 사용 - 컴포넌트 밖
const [val, setVal] = useState(0);
function App() { ... }

// 잘못된 사용 - 조건문 안
function App() {
  if (someCondition) {
    const [val, setVal] = useState(0); // 안 됨!
  }
}
```

---

## 6. 조건부 렌더링

State에 따라 다른 UI를 보여주는 방법은 여러 가지가 있음

### 방법 1: 삼항 연산자

```jsx
{!selectedTopic ? <p>Please select a topic</p> : null}
{selectedTopic ? (
  <div id="tab-content">
    <h3>{EXAMPLES[selectedTopic].title}</h3>
    <p>{EXAMPLES[selectedTopic].description}</p>
  </div>
) : null}
```

### 방법 2: && 단축 평가

```jsx
{!selectedTopic && <p>Please select a topic</p>}
{selectedTopic && (
  <div id="tab-content">
    <h3>{EXAMPLES[selectedTopic].title}</h3>
  </div>
)}
```

### 방법 3: if문으로 미리 변수에 담기 (가장 깔끔!)

```jsx
function App() {
  const [selectedTopic, setSelectedTopic] = useState();

  // JSX를 변수에 미리 담아두기
  let tabContent = <p>Please select a topic</p>;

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
    <section>
      <menu>...</menu>
      {tabContent} {/* 변수만 넣으면 됨 */}
    </section>
  );
}
```

---

## 7. CSS 동적 스타일링

선택된 탭에 `active` 클래스를 동적으로 붙여주는 예

```jsx
// App.jsx - isSelected prop 전달
<TabButton
  isSelected={selectedTopic === 'components'}
  onSelect={() => handleSelect('components')}
>
  Components
</TabButton>
```

```jsx
// TabButton.jsx - isSelected에 따라 클래스명 변경
export default function TabButton({ children, onSelect, isSelected }) {
  return (
    <li>
      <button
        className={isSelected ? 'active' : undefined}
        onClick={onSelect}
      >
        {children}
      </button>
    </li>
  );
}
```

> `undefined`를 쓰면 해당 속성 자체가 렌더링 X -> `''`(빈 문자열)보다 깔끔!

---

## 8. 리스트 데이터 동적 출력

배열 데이터를 `.map()`으로 순회해서 컴포넌트를 자동으로 생성

```jsx
// 하드코딩 방식
<ul>
  <CoreConcept title={CORE_CONCEPTS[0].title} ... />
  <CoreConcept title={CORE_CONCEPTS[1].title} ... />
  <CoreConcept title={CORE_CONCEPTS[2].title} ... />
  <CoreConcept title={CORE_CONCEPTS[3].title} ... />
</ul>

// map()으로 동적 생성
<ul>
  {CORE_CONCEPTS.map((conceptItem) => (
    <CoreConcept key={conceptItem.title} {...conceptItem} />
  ))}
</ul>
```

> `key` prop은 필수!  
> React가 리스트 아이템을 구별하는 데 사용 -> 보통 고유한 `id`나 `title`을 씀

---

## 컴포넌트 파일 분리

모든 컴포넌트를 `App.jsx` 하나에 몰아넣지 말고 파일로 분리!!!

```
src/
├── components/
│   ├── Header/
│   │   ├── Header.jsx
│   │   └── Header.css      ← 컴포넌트별 CSS 파일도 분리
│   ├── CoreConcept.jsx
│   └── TabButton.jsx
├── App.jsx
└── data.js
```

```jsx
// App.jsx
import Header from './components/Header/Header.jsx';
import CoreConcept from './components/CoreConcept.jsx';
import TabButton from './components/TabButton.jsx';
import { CORE_CONCEPTS, EXAMPLES } from './data.js';
```

---
