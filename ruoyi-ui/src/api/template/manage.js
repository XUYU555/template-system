import request from "@/utils/request";

// 查询算法模板
export function getListTemplate(params) {
  return request({
    url: "/template/list/",
    method: "get",
    params: params,
  });
}
