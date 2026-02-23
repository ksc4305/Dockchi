
## 1. 프로젝트 시작하기

### 프로젝트 생성 방법

```bash
npm create vite@latest 파일명
```

또는

```bash
npx create-react-app 이름
```

> `npx`는 npm에 있는 프로그램을 바로 설치해서 실행하는 명령어

---

## 2. CSS 스타일 적용 방법

### 방법 1: Inline 스타일

```jsx
const Hello = function() {
  return (
    <div>
      <h1 style={{
        color: "red",
        borderRight: "2px solid #000",
        marginBottom: "30px",
        opacity: 0.5
      }}>Hello</h1>
      <World />
    </div>
  )
}
```

### 방법 2: CSS 파일 활용

>`app.css`는 app 컴포넌트에만 적용되는 것이 아니라 전역적으로 적용 됨

**모듈 CSS 사용하기:**

1. `이름.module.css` 파일 생성
2. 연결: `import styles from './이름.module.css';`

```jsx
import styles from "./Hello.module.css";

const Hello = function() {
  return (
    <div>
      <h1 style={{
        color: "red",
        borderRight: "2px solid #000",
        marginBottom: "30px",
        opacity: 0.5,
      }}>Hello</h1>
      <div className={styles.box}>Hello</div>
      <World />
    </div>
  )
}
```

---

## 3. 이벤트 처리하는 방법

### 함수를 만들어서 처리

```jsx
const Hello = function() {
  function showName() {
    console.log('Mike');
  }
  
  return (
    <div>
      <h1>Hello</h1>
      <button onClick={showName}>Show name</button>
      <button onClick={() => {
        console.log(30);
      }}>Show age</button>
    </div>
  )
}
```

### 이벤트 객체 활용

```jsx
function showText(e) {
  console.log(e.target.value)
}

return (
  <div>
    <h1>Hello</h1>
    <button onClick={showName}>Show name</button>
    <button onClick={() => { showAge(10); }}>Show age</button>
    <input type="text" onChange={showText} />
  </div>
)
```

---

## 4. State (컴포넌트의 상태값)

### State가 없을 때의 문제점

```jsx
export default function Hello() {
  let name = "Mike";

  function changeName() {
    name = name === "Mike" ? "Jane" : "Mike";
    console.log(name);
    document.getElementById("name").innerText = name;
  }

  return (
    <div>
      <h1>state</h1>
      <h2 id="name">{name}</h2>
      <button onClick={changeName}>Change</button>
    </div>
  );
}
```

위 코드에서 `name`은 state가 아니므로 `document.getElementById`로 직접 DOM을 조작해야 함

### useState 사용하기

```jsx
import { useState } from "react";

export default function Hello() {
  const [name, setName] = useState("Mike");

  function changeName() {
    const newName = name === "Mike" ? "Jane" : "Mike";
    setName(newName);
  }

  return (
    <div>
      <h1>state</h1>
      <h2 id="name">{name}</h2>
      <button onClick={changeName}>Change</button>
    </div>
  );
}
```

**간단하게 작성하기:**

```jsx
function changeName() {
  setName(name === "Mike" ? "Jane" : "Mike");
}
```

---

## 5. Props

Props를 통해 컴포넌트에 데이터를 전달할 수 있음

### Props 전달하기

```jsx
// App.js
function App() {
  return (
    <div className="App">
      <h3>props : properties</h3>
      <Hello age={10} />
      <Hello age={20} />
      <Hello age={30} />
    </div>
  );
}
```

### Props 받기

```jsx
// Hello.js
export default function Hello(props) {
  console.log(props);
  const [name, setName] = useState("Mike");

  return (
    <div>
      <h2 id="name">{name}({props.age})</h2>
      <button onClick={() => {
        setName(name === "Mike" ? "Jane" : "Mike");
      }}>
        Change
      </button>
    </div>
  );
}
```

### 컴포넌트 간 Props 전달

한 컴포넌트가 가지고 있는 props를 다른 컴포넌트로 넘길 수 있음

```jsx
// UserName.js
export default function UserName({name}) {
  return <p>Hello, {name}</p>
}

// Hello.js
import UserName from "./UserName";

export default function Hello({ age }) {
  const [name, setName] = useState("Mike");

  return (
    <div>
      <h2 id="name">{name}({age})</h2>
      <UserName name={name} />
      <button onClick={() => {
        setName(name === "Mike" ? "Jane" : "Mike");
      }}>
        Change
      </button>
    </div>
  );
}
```

> `{name}`은 Hello.js 컴포넌트에서는 state이지만, UserName 컴포넌트 입장에서는 props임

### Props와 조건부 렌더링

```jsx
const [name, setName] = useState("Mike");
const msg = age > 19 ? "성인 입니다." : "미성년자 입니다.";

return (
  <div>
    <h2 id="name">{name}({age}) : {msg}</h2>
    <UserName name={name} />
    <button onClick={() => {
      setName(name === "Mike" ? "Jane" : "Mike");
    }}>
      Change
    </button>
  </div>
);
```

---

## 6. 더미 데이터 구현과 map() 반복문

### 더미 데이터 준비

DB를 만들고 JSON 파일을 생성

```json
// data.json
{
  "days": [
    { "id": 1, "day": 1 },
    { "id": 2, "day": 2 },
    { "id": 3, "day": 3 }
  ],
  "words": [
    {
      "id": 1,
      "day": 1,
      "eng": "book",
      "kor": "책",
      "isDone": false
    },
    {
      "id": 2,
      "day": 1,
      "eng": "apple",
      "kor": "사과",
      "isDone": false
    }
  ]
}
```

### 더미 데이터 불러오기

```jsx
import dummy from "../db/data.json";
```

### map()으로 반복 렌더링

배열을 받아서 JSX를 반환하는 map() 메서드를 사용

```jsx
// DayList.js
import dummy from "../db/data.json";

export default function DayList() {
  console.log(dummy);
  return (
    <ul className="list_day">
      {dummy.days.map(day => (
        <li key={day.id}>
          Day {day.day}
        </li>
      ))}
    </ul>
  );
}
```

### 테이블로 단어 목록 표시

```jsx
// Day.js
import dummy from "../db/data.json";

export default function Day() {
  const day = 1;
  const wordList = dummy.words.filter(word => word.day === day);
  console.log(wordList);

  return (
    <>
      <table>
        <tbody>
          {wordList.map(word => (
            <tr key={word.id}>
              <td>{word.eng}</td>
              <td>{word.kor}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
```

---

## 7. 라우터 구현 (react-router-dom)

### 설치

```bash
npm install react-router-dom
```

### 라우터 설정

```jsx
// App.js
import { BrowserRouter, Route, Switch } from "react-router-dom";
import Day from "./component/Day";
import DayList from "./component/DayList";
import Header from "./component/Header";

function App() {
  return (
    <BrowserRouter>
      <div className="App">
        <Header />
        <Switch>
          <Route exact path="/">
            <DayList />
          </Route>
          <Route path="/day">
            <Day />
          </Route>
        </Switch>
      </div>
    </BrowserRouter>
  );
}

export default App;
```

> `exact` 속성을 사용하지 않으면 `/`와 `/day` 모두 매칭되어 두 컴포넌트가 함께 렌더링됨

### Link 사용하기

페이지 이동 시 `<a>` 태그 대신 `<Link>` 컴포넌트를 사용

```jsx
import { Link } from "react-router-dom";
import dummy from "../db/data.json";

export default function DayList() {
  return (
    <ul className="list_day">
      {dummy.days.map(day => (
        <li key={day.id}>
          <Link to={`/day/${day.day}`}>Day {day.day}</Link>
        </li>
      ))}
    </ul>
  );
}
```

### URL 파라미터 사용하기

```jsx
<Route path="/day/:day">
  <Day />
</Route>
```

만약 `day1`로 들어왔을 때, `:day`를 통해 `day`라는 변수로 `1`이라는 값을 얻을 수 있음

---

## 8. json-server와 REST API

### REST API란?

URL 주소와 메서드로 CRUD 요청을 하는 것

- **Create**: POST
- **Read**: GET
- **Update**: PUT
- **Delete**: DELETE

### json-server 설치 및 실행

```bash
npm install -g json-server
```

```bash
json-server --watch ./src/db/data.json --port 3001
```

### 체크박스 구현

```jsx
// Day.js
<h2>Day {day}</h2>
<table>
  <tbody>
    {wordList.map(word => (
      <tr key={word.id}>
        <td>
          <input type="checkbox" />
        </td>
        <td>{word.eng}</td>
        <td>{word.kor}</td>
        <td>
          <button>뜻 보기</button>
          <button className="btn_del">삭제</button>
        </td>
      </tr>
    ))}
  </tbody>
</table>
```

### 단어 컴포넌트 분리

뜻 보이기/숨기기 기능을 위해 별도의 Word 컴포넌트를 생성

```jsx
// Word.js
import { useState } from "react";

export default function Word({ word }) {
  const [isShow, setIsShow] = useState(false);
  const [isDone, setIsDone] = useState(word.isDone);

  function toggleShow() {
    setIsShow(!isShow);
  }

  function toggleDone() {
    setIsDone(!isDone);
  }

  return (
    <tr className={isDone ? "off" : ""}>
      <td>
        <input type="checkbox" checked={isDone} onChange={toggleDone} />
      </td>
      <td>{word.eng}</td>
      <td>{isShow && word.kor}</td>
      <td>
        <button onClick={toggleShow}>
          뜻 {isShow ? "숨기기" : "보기"}
        </button>
        <button className="btn_del">삭제</button>
      </td>
    </tr>
  );
}
```

>`class`로 작성해도 동작하지만 경고가 발생함 BUT -> React에서는 `className`을 사용하는 것을 권장!!!

---

## 9. useEffect와 fetch()로 API 호출

### useEffect란?

어떤 상태값이 바뀌었을 때 동작하는 함수를 작성할 수 있음

```jsx
import { useEffect, useState } from "react";

export default function DayList() {
  const [days, setDays] = useState([]);
  const [count, setCount] = useState(0);

  function onClick() {
    setCount(count + 1);
  }

  useEffect(() => {
    console.log("Count change");
  });

  return (
    <>
      <ul className="list_day">
        {days.map(day => (
          <li key={day.id}>
            <Link to={`/day/${day.day}`}>Day {day.day}</Link>
          </li>
        ))}
      </ul>
      <button onClick={onClick}>{count}</button>
    </>
  );
}
```

매번 변경이 일어날 때마다 함수가 호출될 수 있음

### 의존성 배열 사용

```jsx
useEffect(() => {
  console.log("Count change");
}, [count]);
```

`count`가 변경되었을 때만 이 함수가 실행됨

### 최초 렌더링 시에만 실행

```jsx
useEffect(() => {
  fetch("http://localhost:3001/days")
    .then(res => {
      return res.json();
    })
    .then(data => {
      setDays(data);
    });
}, []);
```

빈 배열 `[]`을 전달하면 컴포넌트가 렌더링 완료되고 최초 한 번만 API가 호출함

---

## 10. Custom Hooks

자신만의 커스텀 훅을 만들 수 있습니다. `use`로 시작하는 이름을 사용하면 됨

### useFetch 훅 만들기

```jsx
// hooks/useFetch.js
import { useEffect, useState } from "react";

export default function useFetch(url) {
  const [data, setData] = useState([]);

  useEffect(() => {
    fetch(url)
      .then(res => {
        return res.json();
      })
      .then(data => {
        setData(data);
      });
  }, [url]);

  return data;
}
```

### useFetch 사용하기

```jsx
// DayList.js
import { Link } from "react-router-dom";
import useFetch from "../hooks/useFetch";

export default function DayList() {
  const days = useFetch("http://localhost:3001/days");

  return (
    <ul className="list_day">
      {days.map(day => (
        <li key={day.id}>
          <Link to={`/day/${day.day}`}>Day {day.day}</Link>
        </li>
      ))}
    </ul>
  );
}
```

API로 데이터를 받는 부분을 `const days` 한 줄로 깔끔하게 처리할 수 있음!

---

## 11. PUT과 DELETE

### PUT으로 데이터 수정

```jsx
// Word.js
function toggleDone() {
  fetch(`http://localhost:3001/words/${word.id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      ...word,
      isDone: !isDone,
    }),
  })
  .then(res => {
    if(res.ok) {
      setIsDone(!isDone);
    }
  });
}
```

- **Content-Type**: 보내는 리소스의 타입을 의미
- **body**: 수정을 위한 정보를 JSON으로 변환하여 전달

### DELETE로 데이터 삭제

```jsx
function del() {
  if (window.confirm("삭제 하시겠습니까?")) {
    fetch(`http://localhost:3001/words/${word.id}`, {
      method: "DELETE",
    }).then(res => {
      if (res.ok) {
        setWord({ id: 0 });
      }
    });
  }
}

if(word.id === 0) {
  return null;
}
```

---

## 12. POST와 useHistory

### 단어 추가 폼 만들기

```jsx
// CreateWord.js
import { useRef } from "react";
import useFetch from "../hooks/useFetch";

export default function CreateWord() {
  const days = useFetch("http://localhost:3001/days");

  function onSubmit(e) {
    e.preventDefault();

    console.log(engRef.current.value);
    console.log(korRef.current.value);
    console.log(dayRef.current.value);
  }

  const engRef = useRef(null);
  const korRef = useRef(null);
  const dayRef = useRef(null);

  return (
    <form onSubmit={onSubmit}>
      <div className="input_area">
        <label>Eng</label>
        <input type="text" placeholder="computer" ref={engRef} />
      </div>
      <div className="input_area">
        <label>Kor</label>
        <input type="text" placeholder="컴퓨터" ref={korRef} />
      </div>
      <div className="input_area">
        <label>Day</label>
        <select ref={dayRef}>
          {days.map(day => (
            <option key={day.id} value={day.day}>
              {day.day}
            </option>
          ))}
        </select>
      </div>
      <button>저장</button>
    </form>
  );
}
```

### useRef

`useRef`를 사용하면 DOM에 접근할 수 있음

```jsx
const engRef = useRef(null);
const korRef = useRef(null);
const dayRef = useRef(null);
```

### POST로 데이터 생성

```jsx
import { useHistory } from "react-router";

function onSubmit(e) {
  e.preventDefault();

  fetch("http://localhost:3001/words", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      day: dayRef.current.value,
      eng: engRef.current.value,
      kor: korRef.current.value,
      isDone: false,
    }),
  }).then(res => {
    if (res.ok) {
      alert("생성이 완료 되었습니다");
      history.push(`/day/${dayRef.current.value}`);
    }
  });
}

const history = useHistory();
```

### useHistory

페이지 이동을 프로그래밍 방식으로 제어할 수 있음

```jsx
history.push('/path'); // 페이지 이동
```

### Day 추가 기능

```jsx
// CreateDay.js
import { useHistory } from "react-router";
import useFetch from "../hooks/useFetch";

export default function CreateDay() {
  const days = useFetch("http://localhost:3001/days");
  const history = useHistory();

  function addDay() {
    fetch("http://localhost:3001/days", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        day: days.length + 1,
      }),
    }).then(res => {
      if (res.ok) {
        alert("생성이 완료 되었습니다");
        history.push("/");
      }
    });
  }

  return (
    <div>
      <h3>현재 일수 : {days.length}일</h3>
      <button onClick={addDay}>Day 추가</button>
    </div>
  );
}
```

---