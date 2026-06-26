## 议题多级目录

``` javascript
    that.state.topic = [
        {
            "id": "a1",
            "title": "1",
            "datums": [
                {
                    title: "f1"
                },
                {
                    title: "f2"
                }
            ],
            "children": [
                {
                    "id": "a11",
                    "title": "11",
                    "datums": [
                        {
                            title: "f11"
                        },
                        {
                            title: "f12"
                        }
                    ],
                    "children": [
                        {
                            "id": "a111",
                            "title": "111",
                            "datums": [
                                {
                                    title: "f111"
                                },
                                {
                                    title: "f112"
                                }
                            ]
                        }
                    ]
                }
            ]
        },
        {
            "id": "a2",
            "title": "2",
            "children": [
                {
                    "id": "a22",
                    "title": "22",
                    "children": [
                        {
                            "id": "a221",
                            "title": "2221"
                        },
                        {
                            "id": "a222",
                            "title": "2222",
                            "children": [
                                {
                                    "id": "a2221",
                                    "title": "22221"
                                }
                            ]
                        }
                    ]
                }
            ]
        },
        {
            "id": "a3",
            "title": "3",
            "datums": [
                {
                    title: "f111"
                },
                {
                    title: "f112"
                }
            ],
            "children": [
                {
                    "id": "a33",
                    "title": "33",
                    "datums": [
                        {
                            title: "f111"
                        },
                        {
                            title: "f112"
                        }
                    ]
                }
            ]
        },
        {
            "id": "a4",
            "title": "4"
        },
        {
            "id": "a5",
            "title": "5",
            "children": [
                {
                    "id": "a55",
                    "title": "55",
                    "datums": [
                        {
                            title: "f551"
                        },
                        {
                            title: "f552"
                        }
                    ]
                }
            ]
        }
    ];
```